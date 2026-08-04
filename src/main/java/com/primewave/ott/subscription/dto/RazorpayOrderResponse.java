package com.primewave.ott.subscription.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RazorpayOrderResponse {
    private Long subscriptionId;      // our DB subscription id
    private String razorpayOrderId;   // Razorpay order id (use on frontend)
    private String razorpayKeyId;     // Razorpay public key (use on frontend)
    private Integer amountPaise;
    private String currency;
    private String planName;
}