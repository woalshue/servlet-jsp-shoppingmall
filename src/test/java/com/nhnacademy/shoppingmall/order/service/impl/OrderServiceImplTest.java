package com.nhnacademy.shoppingmall.order.service.impl;

import com.nhnacademy.shoppingmall.cart.domain.CartResponse;
import com.nhnacademy.shoppingmall.cart.domain.CartViewDto;
import com.nhnacademy.shoppingmall.cart.service.CartService;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.exception.OrderInvalidException;
import com.nhnacademy.shoppingmall.order.exception.OrderItemException;
import com.nhnacademy.shoppingmall.order.exception.OrderNotFoundException;
import com.nhnacademy.shoppingmall.order.repository.OrderItemRepository;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.point.exception.InsufficientPointException;
import com.nhnacademy.shoppingmall.point.service.PointService;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    private User mockUser;
    private Order mockOrder;

    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserService userService;
    @Mock
    private ProductService productService;
    @Mock
    private PointService pointService;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private CartService cartService;

    @InjectMocks
    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        mockUser = new User("testUser",
                "testing",
                "testPassword",
                "19990909",
                User.Auth.ROLE_USER,
                1_000_000,
                LocalDateTime.now(),
                null,
                false
        );
        mockOrder = new Order(1,
                "testUser",
                50000,
                50000,
                500,
                LocalDateTime.now(),
                Order.Status.CONFIRMED,
                "재민이 집"
        );
    }

    @Test
    @DisplayName("saveOrder - normal order")
    void saveOrderTest() { // 이게 Success인거인듯? 마자
        List<OrderItem> items = List.of(new OrderItem(1, 1, 2, 25000));
        when(userService.getUser("testUser")).thenReturn(mockUser);
        when(productRepository.getStockForUpdate(1)).thenReturn(10);
        when(pointService.calculate(50000)).thenReturn(500);
        when(orderRepository.save(any(Order.class))).thenReturn(1);
        int orderId = orderService.saveOrder("testUser", "재민이 집", items); // 이거 잘못 썻었음
        assertEquals(1, orderId);
        verify(orderItemRepository, times(1)).save(any(OrderItem.class));
        verify(pointService, times(1)).deductPoint(eq("testUser"), eq(1), eq(50000), anyString());
        verify(pointService, times(1)).earnPoint(eq("testUser"), eq(1), eq(500), anyString());
    }

    @Test
    @DisplayName("saveOrder - (fail)insufficient user's point")
    void saveOrderInsufficientPointTest() {
        OrderItem orderItem = new OrderItem(1, 0, 1, 1000001);
        List<OrderItem> orderItemList = List.of(orderItem);

        when(this.userService.getUser(mockUser.getUserId())).thenReturn(mockUser);

        assertThrows(OrderInvalidException.class, () -> {
            this.orderService.saveOrder(mockUser.getUserId(), "내 집", orderItemList);
        });

        // 실패했으니까 포인트차감 호출 안 됐는지 확인
        verify(this.pointService, never()).deductPoint(anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    @DisplayName("saveOrder - (fail) insufficient stock")
    void saveOrderInsufficientStock() {
        OrderItem orderItem = new OrderItem(1, 0, 10, 100); // 10개 주문

        when(this.userService.getUser(mockUser.getUserId())).thenReturn(mockUser);

        // 재고가 다섯개밖에 없다고 가정
        when(this.productRepository.getStockForUpdate(1)).thenReturn(5);

        assertThrows(OrderItemException.class, () -> {
            this.orderService.saveOrder(mockUser.getUserId(), "테스트주소", List.of(orderItem));
        });
    }

    @Test
    @DisplayName("updateStatus - confirmed")
    void updateStatus_confirmed() {
        when(orderRepository.findByOrderId(1)).thenReturn(Optional.of(mockOrder));
        when(orderRepository.updateStatus(1, Order.Status.CONFIRMED)).thenReturn(1);
        int result = orderService.updateStatus(1, Order.Status.CONFIRMED);
        assertEquals(1, result);
        verify(orderRepository, times(1)).updateStatus(1, Order.Status.CONFIRMED);
    }

    @Test
    @DisplayName("updateStatus - cancelled")
    void updateStatus_cancelled() {
        when(this.orderRepository.findByOrderId(mockOrder.getOrderId())).thenReturn(Optional.of(mockOrder));

        OrderItem item = new OrderItem(101, mockOrder.getOrderId(), 2, 25000); // 2개 * 2.5만원
        when(this.orderItemRepository.findAllByOrderId(mockOrder.getOrderId())).thenReturn(List.of(item));

        when(this.orderRepository.updateStatus(mockOrder.getOrderId(), Order.Status.CANCELLED)).thenReturn(1);

        this.orderService.updateStatus(mockOrder.getOrderId(), Order.Status.CANCELLED);

        // 포인트환불 -> 50000원 다시 적립해줘야 함
        verify(this.pointService).earnPoint(
                eq(mockOrder.getUserId()),
                eq(mockOrder.getOrderId()),
                eq(50000),
                contains("환불")
        );

        // 적립회수 -> 살 때 받았던 500원 다시 차감
        verify(this.pointService).deductPoint(
                eq(mockOrder.getUserId()),
                eq(mockOrder.getOrderId()),
                eq(500),
                contains("적립회수")
        );

        // 재고복구 -> 취소된 수량 2개
        verify(this.productService).updateProductStock(101, 2);

        verify(this.orderRepository).updateStatus(mockOrder.getOrderId(), Order.Status.CANCELLED);
    }

    @Test
    @DisplayName("getOrder - normal")
    void getOrder_success() {
        when(orderRepository.findByOrderIdAndUserId(1, "testUser")).thenReturn(Optional.of(mockOrder));
        Order result = orderService.getOrder(1, "testUser");
        assertNotNull(result);
        verify(orderRepository, times(1)).findByOrderIdAndUserId(1, "testUser");
    }


    @Test
    @DisplayName("getOrder - OrderNotFoundException")
    void getOrder_withOutUserId() {
        when(orderRepository.findByOrderIdAndUserId(999, "testUser")).thenReturn(Optional.empty());
        assertThrows(OrderNotFoundException.class,
                () -> orderService.getOrder(999, "testUser"));
    }

    @Test
    @DisplayName("getOrder - OrderInvalidException")
    void getOrder_invalidOrderId() {
        assertThrows(OrderInvalidException.class,
                () -> orderService.getOrder(0));
        verify(orderRepository, never()).findByOrderId(anyInt());
    }

    @Test
    @DisplayName("getMyOrder - paging")
    void getMyOrdersTest() {
        Page<Order> mockPage = new Page<>(List.of(mockOrder), 1L, 1, 10);
        when(orderRepository.findAllByUserId("testUser", 1, 10)).thenReturn(mockPage);
        Page<Order> result = orderService.getMyOrders("testUser", 1, 10);
        assertNotNull(result);
        verify(orderRepository, times(1)).findAllByUserId("testUser", 1, 10);
    }

    @Test
    @DisplayName("getActiveUserOrdersTest - normal")
    void getActiveUserOrdersTest() {
        Page<Order> mockPage = new Page<>(List.of(), 1L, 1, 10);
        when(orderRepository.findAllByActiveUser(1, 10)).thenReturn(mockPage);
        Page<Order> result = orderService.getActiveUserOrders(1, 10);
        assertNotNull(result);
        verify(orderRepository, times(1)).findAllByActiveUser(1, 10);

    }

    @Test
    @DisplayName("getActiveUserOrdersTest- OrderInvalidException")
    void getActiveUserOrdersTest_invalidPage() {
        int invalidPage = 0; // 원래 1보다 작아야 함
        int pageSize = 10;

        assertThrows(OrderInvalidException.class, () -> {
            this.orderService.getActiveUserOrders(invalidPage, pageSize);
        });

        verify(this.orderRepository, never()).findAllByActiveUser(anyInt(), anyInt());
    }

    @Test
    @DisplayName("cancelOrder - normal cancel")
    void cancelOrder_success() {
        when(orderRepository.findByOrderId(1)).thenReturn(Optional.of(mockOrder));
        when(orderItemRepository.findAllByOrderId(1)).thenReturn(List.of());
        when(orderRepository.updateStatus(1, Order.Status.CANCELLED)).thenReturn(1);
        orderService.cancelOrder(1, "testUser");
        verify(orderRepository, times(1)).updateStatus(1, Order.Status.CANCELLED);

    }


    @Test
    @DisplayName("cancelOrder - OrderNotFoundException")
    void cancelOrder_notFound() {
        // 주문 취소 실패 -> 타인의 주문을 막 취소하려고 할때
        String wrongUserId = "other";

        when(this.orderRepository.findByOrderId(mockOrder.getOrderId())).thenReturn(Optional.of(mockOrder));

        OrderNotFoundException exception = assertThrows(OrderNotFoundException.class, () -> {
            this.orderService.cancelOrder(mockOrder.getOrderId(), wrongUserId);
        });

        assertTrue(exception.getMessage().contains("unauthorized"));

        // 권한 없으니까 업뎃 되면 안됨
        verify(this.orderRepository, never()).updateStatus(anyInt(), any());

        // 재고 변화도 일어나서는 안됨
        verify(this.productService, never()).updateProductStock(anyInt(), anyInt());
    }

    @Test
    @DisplayName("placeOrder - OrderInvalidException")
    void placeOrder_emptyCart() {
        // 장바구니 비었을때

        // 유저정보 조회는 성공 하도록
        when(this.userService.getUser(mockUser.getUserId())).thenReturn(mockUser);

        // 장바구니 조회했는데 아이템 암것도 없는 결과
        CartResponse emptyCartResponse = new CartResponse(List.of(), 0);
        when(this.cartService.getCartItems(mockUser.getUserId())).thenReturn(emptyCartResponse);

        // 장바구니 비었으니까 이거 터져야 함
        OrderInvalidException exception = assertThrows(OrderInvalidException.class, () -> {
            this.orderService.placeOrder(mockUser.getUserId(), "재민이네 집");
        });

        assertEquals("cart is empty", exception.getMessage());

        // 장바구니 비었으니까 주문 저장, 장바구니 비우기는 호출되면 안됨
        verify(this.orderRepository, never()).save(any(Order.class));
        verify(this.cartService, never()).clearCart(mockUser.getUserId());
    }

    @Test
    @DisplayName("placeOrder - normal")
    void placeOrder_success() {
        CartViewDto cartViewDto = new CartViewDto(1, 1, "testProduct", 25000, 2, 50000);
        CartResponse cartResponse = new CartResponse(List.of(cartViewDto), 50000);
        when(userService.getUser("testUser")).thenReturn(mockUser);
        when(cartService.getCartItems("testUser")).thenReturn(cartResponse);
        when(productRepository.getStockForUpdate(1)).thenReturn(10);
        when(pointService.calculate(50000)).thenReturn(500);
        when(orderRepository.save(any(Order.class))).thenReturn(1);
        int orderId = orderService.placeOrder("testUser", "재민이 집");
        assertEquals(1, orderId);
        verify(cartService, times(1)).clearCart("testUser");
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("placeOrder - insufficientPointException")
    void placeOrder_insufficient() {
        User poorUser = new User("testUser", "user", "password", "19990909", User.Auth.ROLE_USER, 100, LocalDateTime.now(), null, false);
        CartViewDto cartViewDto = new CartViewDto(1, 1, "testProduct", 25000, 2, 50000);
        CartResponse cartResponse = new CartResponse(List.of(cartViewDto), 50000);
        when(userService.getUser("testUser")).thenReturn(poorUser);
        when(cartService.getCartItems("testUser")).thenReturn(cartResponse);
        assertThrows(InsufficientPointException.class, () -> orderService.placeOrder("testUser", "재민이 집"));
        verify(orderRepository, never()).save(any());
        verify(cartService, never()).clearCart(anyString());

    }

    @Test
    @DisplayName("totalCount")
    void totalCountTest() {
        when(orderRepository.totalCount()).thenReturn(10L);
        assertEquals(10L, orderService.totalCount());
    }

    @Test
    @DisplayName("confirmedTotalCount")
    void confirmedTotalCount() {
        when(orderRepository.confirmedTotalCount()).thenReturn(5L);
        assertEquals(5L, orderService.confirmedTotalCount());
    }

    @Test
    @DisplayName("shippingTotalCount")
    void shippingTotalCountTest() {
        when(orderRepository.shippingTotalCount()).thenReturn(5L);
        assertEquals(5L, orderService.shippingTotalCount());
    }

    @Test
    @DisplayName("deliveredTotalCount")
    void deliveredTotalCount() {
        when(orderRepository.deliveredTotalCount()).thenReturn(2L);
        assertEquals(2L, orderService.deliveredTotalCount());
    }

    @Test
    @DisplayName("cancelledTotalCount")
    void cancelledTotalCountTest() {
        when(orderRepository.cancelledTotalCount()).thenReturn(1L);
        assertEquals(1L, orderService.cancelledTotalCount());
    }
}
