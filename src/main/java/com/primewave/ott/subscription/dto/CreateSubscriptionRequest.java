package com.primewave.ott.subscription.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSubscriptionRequest {

    @NotNull(message = "Plan ID is required")
    private Long planId;
} 