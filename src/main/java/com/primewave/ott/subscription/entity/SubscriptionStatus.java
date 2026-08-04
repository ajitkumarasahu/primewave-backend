package com.primewave.ott.subscription.entity;

public enum SubscriptionStatus {
    ACTIVE,
    CANCELLED,
    EXPIRED,
    PAST_DUE,
    PENDING   // created but payment not yet verified
}