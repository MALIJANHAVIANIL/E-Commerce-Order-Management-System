package com.example.ordermanagement.service.impl;

import com.example.ordermanagement.dto.request.CouponRequest;
import com.example.ordermanagement.dto.response.CouponResponse;
import com.example.ordermanagement.entity.Coupon;
import com.example.ordermanagement.entity.DiscountType;
import com.example.ordermanagement.exception.BadRequestException;
import com.example.ordermanagement.exception.ResourceNotFoundException;
import com.example.ordermanagement.repository.CouponRepository;
import com.example.ordermanagement.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;

    @Override
    @Transactional
    public CouponResponse createCoupon(CouponRequest couponRequest) {
        if (couponRepository.existsByCodeIgnoreCase(couponRequest.getCode())) {
            throw new BadRequestException("Coupon code '" + couponRequest.getCode() + "' already exists");
        }

        Coupon coupon = Coupon.builder()
                .code(couponRequest.getCode().toUpperCase())
                .discountType(couponRequest.getDiscountType())
                .discountValue(couponRequest.getDiscountValue())
                .minimumOrderAmount(couponRequest.getMinimumOrderAmount())
                .maximumDiscount(couponRequest.getMaximumDiscount())
                .expiryDate(couponRequest.getExpiryDate())
                .active(couponRequest.isActive())
                .build();

        Coupon saved = couponRepository.save(coupon);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public CouponResponse updateCoupon(Long id, CouponRequest couponRequest) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));

        if (!coupon.getCode().equalsIgnoreCase(couponRequest.getCode()) &&
                couponRepository.existsByCodeIgnoreCase(couponRequest.getCode())) {
            throw new BadRequestException("Coupon code '" + couponRequest.getCode() + "' already exists");
        }

        coupon.setCode(couponRequest.getCode().toUpperCase());
        coupon.setDiscountType(couponRequest.getDiscountType());
        coupon.setDiscountValue(couponRequest.getDiscountValue());
        coupon.setMinimumOrderAmount(couponRequest.getMinimumOrderAmount());
        coupon.setMaximumDiscount(couponRequest.getMaximumDiscount());
        coupon.setExpiryDate(couponRequest.getExpiryDate());
        coupon.setActive(couponRequest.isActive());

        Coupon updated = couponRepository.save(coupon);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public CouponResponse getCouponById(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));
        return mapToResponse(coupon);
    }

    @Override
    @Transactional(readOnly = true)
    public CouponResponse getCouponByCode(String code) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "code", code));
        return mapToResponse(coupon);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponResponse> getAllCoupons() {
        return couponRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteCoupon(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));
        couponRepository.delete(coupon);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateDiscount(String couponCode, BigDecimal orderTotal) {
        if (couponCode == null || couponCode.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        Coupon coupon = couponRepository.findByCodeIgnoreCase(couponCode)
                .orElseThrow(() -> new BadRequestException("Invalid coupon code: " + couponCode));

        if (!coupon.isActive()) {
            throw new BadRequestException("Coupon code '" + couponCode + "' is inactive");
        }

        if (coupon.isExpired()) {
            throw new BadRequestException("Coupon code '" + couponCode + "' has expired");
        }

        if (coupon.getMinimumOrderAmount() != null && orderTotal.compareTo(coupon.getMinimumOrderAmount()) < 0) {
            throw new BadRequestException("Minimum order amount for coupon '" + couponCode + "' is " + coupon.getMinimumOrderAmount());
        }

        BigDecimal discount = BigDecimal.ZERO;
        if (coupon.getDiscountType() == DiscountType.FIXED_AMOUNT) {
            discount = coupon.getDiscountValue();
        } else if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = orderTotal.multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        if (coupon.getMaximumDiscount() != null && discount.compareTo(coupon.getMaximumDiscount()) > 0) {
            discount = coupon.getMaximumDiscount();
        }

        if (discount.compareTo(orderTotal) > 0) {
            discount = orderTotal;
        }

        return discount;
    }

    private CouponResponse mapToResponse(Coupon coupon) {
        return CouponResponse.builder()
                .id(coupon.getId())
                .code(coupon.getCode())
                .discountType(coupon.getDiscountType())
                .discountValue(coupon.getDiscountValue())
                .minimumOrderAmount(coupon.getMinimumOrderAmount())
                .maximumDiscount(coupon.getMaximumDiscount())
                .expiryDate(coupon.getExpiryDate())
                .active(coupon.isActive())
                .expired(coupon.isExpired())
                .build();
    }
}
