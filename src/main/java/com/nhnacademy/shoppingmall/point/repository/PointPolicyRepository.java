package com.nhnacademy.shoppingmall.point.repository;

public interface PointPolicyRepository {

    int save(double rate);

    Double findRecent();
}
