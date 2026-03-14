package com.nhnacademy.shoppingmall.cart.domain;

public record CartViewDto(
        Integer cartItemId,
        Integer productId,
        String productName,  // JOIN으로 가져온 상품명
        int price,           // JOIN으로 가져온 가격
        int quantity,
        int totalPrice       // (price * quantity) 서비스에서 계산
) {
    public Integer getCartItemId() {
        return cartItemId;
    }
    public Integer getProductId() {
        return productId;
    }
    public String getProductName() {
        return productName;
    }
    public int getPrice() {
        return price;
    }
    public int getQuantity() {
        return quantity;
    }
    public int getTotalPrice() {
        return totalPrice;
    }
}
