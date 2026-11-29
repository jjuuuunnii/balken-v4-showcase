package com.balkensharing.renewalbalkenv3.payment.api;

import com.balkensharing.renewalbalkenv3.common.annotation.bean.Provider;
import com.balkensharing.renewalbalkenv3.payment.api.dto.CapitalCardDetailDto;
import com.balkensharing.renewalbalkenv3.payment.api.dto.CardDetailDto;
import com.balkensharing.renewalbalkenv3.payment.api.dto.PaymentDto;

import java.util.List;
import java.util.Optional;

@Provider
public interface CardProvider {

    // ============== Read ==============
    List<CardDetailDto> readCardDetails(Long userId);

    Optional<CapitalCardDetailDto> readCapitalCardDetail(Long userId);

    // ============== Check ==============
    boolean checkCardRegistered(Long userId);

    // ============= Validate ============

    // ============= Command ============
    PaymentDto paymentUnpaid(Long userId, Long usageHistoryId, String name, String phone, int amount);

    PaymentDto paymentUsage(Long userId, String name, String phone, int finalAmount, int originalAmount, int pointDiscountAmount, int couponDiscountAmount);

    PaymentDto paymentRebalancingUsage(Long userId, String name, String phone, int amount);

    PaymentDto paymentRebalancingUnpaidUsage(Long userId, Long rebalancingHistoryId, String name, String phone, int amount);
}
