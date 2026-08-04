package com.primewave.ott.subscription.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "plans")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "price_paise", nullable = false)
    private Integer pricePaise; // stored in paise (INR smallest unit, like cents)

    @Column(length = 3)
    @Builder.Default
    private String currency = "INR";

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_interval", nullable = false, length = 20)
    private BillingInterval billingInterval;

    @Enumerated(EnumType.STRING)
    @Column(name = "max_quality", nullable = false, length = 10)
    @Builder.Default
    private VideoQuality maxQuality = VideoQuality.HD;

    @Column(name = "max_screens", nullable = false)
    @Builder.Default
    private Integer maxScreens = 1;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(columnDefinition = "TEXT")
    private String description;
}