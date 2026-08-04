package com.primewave.ott.subscription.dto;

import com.primewave.ott.subscription.entity.BillingInterval;
import com.primewave.ott.subscription.entity.VideoQuality;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreatePlanRequest {

    @NotBlank(message = "Plan name is required")
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @Min(value = 1, message = "Price must be greater than 0")
    private Integer pricePaise; // in paise, e.g. 19900 = ₹199

    @NotNull(message = "Billing interval is required")
    private BillingInterval billingInterval;

    @NotNull(message = "Max quality is required")
    private VideoQuality maxQuality;

    @NotNull(message = "Max screens is required")
    @Min(value = 1, message = "At least 1 screen required")
    private Integer maxScreens;
}