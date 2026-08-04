package com.primewave.ott.subscription.dto;

import com.primewave.ott.subscription.entity.BillingInterval;
import com.primewave.ott.subscription.entity.VideoQuality;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanResponse {
    private Long id;
    private String name;
    private String description;
    private Integer pricePaise;
    private String currency;
    private BillingInterval billingInterval;
    private VideoQuality maxQuality;
    private Integer maxScreens;
    private Boolean isActive;
}