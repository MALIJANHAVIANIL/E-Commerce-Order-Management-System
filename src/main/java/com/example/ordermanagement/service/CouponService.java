package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.request.CouponRequest;
import com.example.ordermanagement.dto.response.CouponResponse;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {
    CouponResponse createCoupon(CouponRequest couponRequest);
    CouponResponse updateCoupon(Long id, CouponRequest couponRequest);
    CouponResponse getCouponById(Long id);
    CouponResponse getCouponByCode(String code);
    List<CouponResponse> getAllCoupons();
    void deleteCoupon(Long id);
    BigDecimal calculateDiscount(String couponCode, BigDecimal orderTotal);
}
