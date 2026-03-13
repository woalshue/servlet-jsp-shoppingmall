package com.nhnacademy.shoppingmall.point.domain;

public record RatePointPolicy(double rate) implements PointPolicy {

    public RatePointPolicy {
        if (rate < 0 || rate > 1) {
            throw new IllegalArgumentException("rate must be between 0 and 1");
        }
    }

    @Override
    public int calculate(int totalPrice) {
        return (int) Math.ceil(totalPrice * rate);
    }
}
