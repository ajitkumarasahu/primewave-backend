package com.primewave.ott.subscription.mapper;

import com.primewave.ott.subscription.dto.PaymentResponse;
import com.primewave.ott.subscription.dto.PlanResponse;
import com.primewave.ott.subscription.dto.SubscriptionResponse;
import com.primewave.ott.subscription.entity.Payment;
import com.primewave.ott.subscription.entity.Plan;
import com.primewave.ott.subscription.entity.Subscription;

public class SubscriptionMapper {

    public static PlanResponse toPlanResponse(Plan plan) {
        return PlanResponse.builder()
            .id(plan.getId())
            .name(plan.getName())
            .description(plan.getDescription())
            .pricePaise(plan.getPricePaise())
            .currency(plan.getCurrency())
            .billingInterval(plan.getBillingInterval())
            .maxQuality(plan.getMaxQuality())
            .maxScreens(plan.getMaxScreens())
            .isActive(plan.getIsActive())
        .build();
    }

    public static SubscriptionResponse toSubscriptionResponse(Subscription sub) {
        return SubscriptionResponse.builder()
            .id(sub.getId())
            .userId(sub.getUser().getId())
            .plan(toPlanResponse(sub.getPlan()))
            .status(sub.getStatus())
            .currentPeriodStart(sub.getCurrentPeriodStart())
            .currentPeriodEnd(sub.getCurrentPeriodEnd())
            .razorpayOrderId(sub.getRazorpayOrderId())
            .razorpayPaymentId(sub.getRazorpayPaymentId())
        .build();
    }

    public static PaymentResponse toPaymentResponse(Payment payment) {
        return PaymentResponse.builder()
            .id(payment.getId())
            .amountPaise(payment.getAmountPaise())
            .currency(payment.getCurrency())
            .status(payment.getStatus())
            .razorpayPaymentId(payment.getRazorpayPaymentId())
            .razorpayOrderId(payment.getRazorpayOrderId())
            .failureReason(payment.getFailureReason())
            .createdAt(payment.getCreatedAt())
            .build();
    }
}