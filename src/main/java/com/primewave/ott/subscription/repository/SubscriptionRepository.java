package com.primewave.ott.subscription.repository;

import com.primewave.ott.subscription.entity.Subscription;
import com.primewave.ott.subscription.entity.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByUserIdAndStatus(Long userId, SubscriptionStatus status);

    Optional<Subscription> findByRazorpayOrderId(String orderId);

    Optional<Subscription> findByRazorpaySubscriptionId(String subscriptionId);
    
    List<Subscription> findByUserId(Long userId);
}