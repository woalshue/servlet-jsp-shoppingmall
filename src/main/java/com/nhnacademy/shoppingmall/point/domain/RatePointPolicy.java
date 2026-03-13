package com.nhnacademy.shoppingmall.point.domain;

public class RatePointPolicy implements PointPolicy {

    private final double rate;

    public RatePointPolicy(double rate) {
        if (rate < 0 || rate > 1) {
            throw new IllegalArgumentException("rate must be between 0 and 1");
        }
        this.rate = rate;
    }

    @Override
    public int calculate(int totalPrice) {
        return (int) Math.ceil(totalPrice * rate);
    }
}
