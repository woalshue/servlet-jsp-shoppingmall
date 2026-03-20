package com.nhnacademy.shoppingmall.order.service.impl;

import com.nhnacademy.shoppingmall.cart.domain.CartResponse;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.exception.*;
import com.nhnacademy.shoppingmall.order.repository.OrderItemRepository;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.point.exception.InsufficientPointException;
import com.nhnacademy.shoppingmall.point.service.PointService;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PointService pointService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartService cartService; // 추가된..

    @Override
    @Transactional
    public int saveOrder(String userId, String deliveryAddress, List<OrderItem> items) {
        // 유저 확인
        User user = this.userService.getUser(userId);

        // 총액 계산
        int totalPrice = items.stream()
                .mapToInt(item -> item.getPrice() * item.getQuantity())
                .sum();

        // 포인트 잔액 검증
        if (!user.isEnoughPoint(totalPrice)) {
            throw new OrderInvalidException("%s is not enough point".formatted(userId));
        }

        // 검증 (상품 재고 검사)
        for (OrderItem item : items) {
            int currentStock = productRepository.getStockForUpdate(item.getProductId());
            if (currentStock < item.getQuantity()) {
                throw new OrderItemException("Not enough stock for item: %d".formatted(item.getProductId()));
            }
        }

        // 포인트 계산
        int pointEarned = pointService.calculate(totalPrice);

        Order order = new Order(userId, totalPrice, totalPrice, pointEarned, LocalDateTime.now(), deliveryAddress);

        int orderId = this.orderRepository.save(order);
        if (orderId <= 0) {  // orderId 검증
            throw new OrderTableException("Error is occurred in orderRepository when getting incremented order_id from DB");
        }

        // 하나씩 저장
        for (OrderItem item : items) {
            orderItemRepository.save(new OrderItem(
                    item.getProductId(),
                    orderId,
                    item.getQuantity(),
                    item.getPrice()
            ));
            this.productService.updateProductStock(item.getProductId(), -item.getQuantity());
        }

        // 차감 / 적립 하면서 내부적으로 히스토리까지 찍음
        this.pointService.deductPoint(userId, orderId, totalPrice, "주문 결제 차감");
        this.pointService.earnPoint(userId, orderId, pointEarned, "주문 결제 적립");

        return orderId;
    }

    @Override
    @Transactional
    public int updateStatus(int orderId, Order.Status status) {
        Order order = this.getOrder(orderId);

        if (Objects.isNull(order)) {
            throw new OrderNotFoundException("order is null");
        }

        log.debug("order_id:{}, Status: {}", orderId, order.getStatus());

        if (status == Order.Status.CANCELLED) {

            // 포인트 다시 돌려줌
            this.pointService.earnPoint(order.getUserId(), orderId, order.getPointUsed(), "주문취소 -> 환불");

            // 적립됐던 포인트 회수
            this.pointService.deductPoint(order.getUserId(), orderId, order.getPointEarned(), "주문취소 -> 적립회수");

            // 재고 복구
            List<OrderItem> orderItems = orderItemRepository.findAllByOrderId(orderId);
            for (OrderItem item : orderItems) {
                this.productService.updateProductStock(item.getProductId(), item.getQuantity());
            }
        }

        return this.orderRepository.updateStatus(orderId, status);
    }

    // 메서드 오버로딩 -> 사용자용 (유저아이디 검증 있음!)
    @Override
    @Transactional
    public Order getOrder(int orderId, String userId) {
        return orderRepository.findByOrderIdAndUserId(orderId, userId).orElseThrow(
                () -> new OrderNotFoundException("order doesn't exist"));
    }

    // 메서드 오버로딩 -> 관리자용 (유저아이디 검증 없음)
    @Override
    @Transactional
    public Order getOrder(int orderId) {
        if (orderId <= 0) {
            throw new OrderInvalidException("orderId cannot be negative or zero");
        }
        return orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("order doesn't exist"));
    }

    @Override
    @Transactional
    public Page<Order> getMyOrders(String userId, int page, int pageSize) {
        return orderRepository.findAllByUserId(userId, page, pageSize);
    }

    @Override
    @Transactional
    public Page<Order> getTotalOrders(int page, int pageSize) {
        return orderRepository.findAllIncludingDeleteUser(page, pageSize);
    }

    @Override
    @Transactional
    public Page<Order> getActiveUserOrders(int page, int pageSize) {
        if (page <= 0) {
            throw new OrderInvalidException("page cannot be negative or zero");
        }
        if (pageSize <= 0) {
            throw new OrderInvalidException("pageSize cannot be negative or zero");
        }
        return orderRepository.findAllByActiveUser(page, pageSize);
    }

    @Override
    @Transactional
    public Page<Order> getDeletedUserOrders(int page, int pageSize) {
        if (page <= 0) {
            throw new OrderInvalidException("page cannot be negative or zero");
        }
        if (pageSize <= 0) {
            throw new OrderInvalidException("pageSize cannot be negative or zero");
        }
        return orderRepository.findAllByDeletedUser(page, pageSize);
    }

    @Override
    @Transactional
    public List<OrderItem> getOrderItems(int orderId, String userId) {
        // Optional
        this.orderRepository.findByOrderIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException("invalid orderId"));

        return this.orderItemRepository.findAllByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public long totalCount() {
        return orderRepository.totalCount();
    }

    @Override
    @Transactional
    public long confirmedTotalCount() {
        return orderRepository.confirmedTotalCount();
    }

    @Override
    @Transactional
    public long shippingTotalCount() {
        return orderRepository.shippingTotalCount();
    }

    @Override
    @Transactional
    public long deliveredTotalCount() {
        return orderRepository.deliveredTotalCount();
    }

    @Override
    @Transactional
    public long cancelledTotalCount() {
        return orderRepository.cancelledTotalCount();
    }

    @Override
    @Transactional
    public void cancelOrder(int orderId, String userId) {

        Order order = this.getOrder(orderId);

        if (!Objects.equals(order.getUserId(), userId)) {
            throw new OrderNotFoundException("unauthorized access to order");
        }
        updateStatus(orderId, Order.Status.CANCELLED);
    }

    // OrderController에서 비즈니스 로직 분리해 온 것임
    @Override
    @Transactional
    public int placeOrder(String userId, String deliveryAddress) {
        User user = this.userService.getUser(userId);

        // 장바구니 아이템 조회
        CartResponse cartResponse = cartService.getCartItems(userId);

        // 검증 (비어있으면 -> 예외(안에 뭐가 있어야 주문을 할 거 아닌가))
        if (cartResponse.getItems().isEmpty()) {
            throw new OrderInvalidException("cart is empty");
        }

        // CartItem -> OrderItem 으로 변환
        List<OrderItem> orderItems = cartResponse.getItems().stream()
                .map(cartItem -> new OrderItem(
                        cartItem.getProductId(),
                        0,
                        cartItem.getQuantity(),
                        cartItem.getPrice()
                )).toList();

        // 만약 돈이 총액보다 적으면
        if (user.getUserPoint() < cartResponse.getGrandTotal()) {
            throw new InsufficientPointException("userPoint is smaller then grandTotal");
        }

        // 주문 세이브 서비스 호출
        int orderId = this.saveOrder(userId, deliveryAddress, orderItems);

        // 주문 성공 후 장바구니 비우기
        this.cartService.clearCart(userId);

        return orderId; // 성공하면 오더아이디 리턴
    }

}
