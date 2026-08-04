package com.primewave.ott.subscription.dto;

import com.primewave.ott.subscription.entity.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private Long id;
    private Integer amountPaise;
    private String currency;
    private PaymentStatus status;
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private String failureReason;
    private LocalDateTime createdAt;
}
