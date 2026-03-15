package com.nhnacademy.shoppingmall.order.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.exception.*;
import com.nhnacademy.shoppingmall.order.repository.OrderItemRepository;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.point.service.PointService;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.service.UserService;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    private final UserService userService;
    private final ProductService productService;
    private final PointService pointService;

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            UserService userService,
                            ProductService productService,
                            PointService pointService) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userService = userService;
        this.productService = productService;
        this.pointService = pointService;
    }

    @Override
    public int saveOrder(String userId, String deliveryAddress, List<OrderItem> items) {

        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new OrderInvalidException("userId cannot be null or blank");
        }
        if (Objects.isNull(deliveryAddress) || deliveryAddress.isBlank()) {
            throw new OrderInvalidException("deliveryAddress cannot be null or blank");
        }
        if (Objects.isNull(items)) {
            throw new OrderItemInvalidException("items cannot be null");
        }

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
            int currentStock = productService.getProduct(item.getProductId()).stock();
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
    public int updateStatus(int orderId, Order.Status status) {
        if (orderId <= 0) {
            throw new OrderInvalidException("orderId cannot be negative or zero");
        }

        if (Objects.isNull(status)) {
            throw new OrderInvalidException("status cannot be null");
        }

        Order order = this.getOrder(orderId);

        if(Objects.isNull(order)) {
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

    @Override
    public Order getOrder(int orderId) {
        if (orderId <= 0) {
            throw new OrderInvalidException("orderId cannot be negative or zero");
        }
        return orderRepository.findByOrderId(orderId).orElseThrow(
                () -> new OrderNotFoundException("order doesn't exist"));
    }

    @Override
    public Page<Order> getMyOrders(String userId, int page, int pageSize) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new OrderInvalidException("userId cannot be null");
        }
        if (page <= 0) {
            throw new OrderInvalidException("page cannot be negative or zero");
        }
        if (pageSize <= 0) {
            throw new OrderInvalidException("pageSize cannot be negative or zero");
        }
        return orderRepository.findAllByUserId(userId, page, pageSize);
    }

    @Override
    public Page<Order> getTotalOrders(int page, int pageSize) {
        if (page <= 0) {
            throw new OrderInvalidException("page cannot be negative or zero");
        }
        if (pageSize <= 0) {
            throw new OrderInvalidException("pageSize cannot be negative or zero");
        }
        return orderRepository.findAllIncludingDeleteUser(page, pageSize);
    }

    @Override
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
    public List<OrderItem> getOrderItems(int orderId) {
        if (orderId <= 0) {
            throw new OrderInvalidException("orderId cannot be negative or zero");
        }

        // Optional
        this.orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("invalid orderId"));

       return this.orderItemRepository.findAllByOrderId(orderId);
    }

    @Override
    public long totalCount() {
        return orderRepository.totalCount();
    }

    @Override
    public long confirmedTotalCount() {
        return orderRepository.confirmedTotalCount();
    }

    @Override
    public long shippingTotalCount() {
        return orderRepository.shippingTotalCount();
    }

    @Override
    public long deliveredTotalCount() {
        return orderRepository.deliveredTotalCount();
    }

    @Override
    public long cancelledTotalCount() {
        return orderRepository.cancelledTotalCount();
    }

}
