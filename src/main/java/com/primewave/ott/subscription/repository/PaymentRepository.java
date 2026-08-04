package com.primewave.ott.subscription.repository;

import com.primewave.ott.subscription.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findBySubscriptionId(Long subscriptionId);

    List<Payment> findBySubscriptionUserIdOrderByCreatedAtDesc(Long userId);
    
}