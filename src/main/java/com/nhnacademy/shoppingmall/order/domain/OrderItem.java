package com.nhnacademy.shoppingmall.order.domain;

import com.nhnacademy.shoppingmall.order.exception.OrderItemInvalidException;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Objects;

@Getter
@ToString
@EqualsAndHashCode
public class OrderItem {

    private final Integer orderItemId;
    private final int productId;
    private final int orderId;
    private final int quantity;
    private final int price;

    public OrderItem(int productId, int orderId, int quantity, int price) {
        this(null, productId, orderId, quantity, price);
    }

    public OrderItem(Integer orderItemId, int productId, int orderId, int quantity, int price) {

        validate(productId, orderId, quantity, price);

        this.orderItemId = orderItemId;
        this.productId = productId;
        this.orderId = orderId;
        this.quantity = quantity;
        this.price = price;
    }

    private void validate(int productId, int orderId, int quantity, int price) {

        if (productId <= 0) {
            throw new OrderItemInvalidException("productId cannot be negative or zero");
        }
        if (orderId <= 0) {
            throw new OrderItemInvalidException("orderId cannot be negative or zero");
        }
        if (quantity <= 0) {
            throw new OrderItemInvalidException("quantity cannot be negative or zero");
        }
        if (price <= 0) {
            throw new OrderItemInvalidException("price cannot be negative or zero"); 
        }
    }
}
