package com.primewave.ott.subscription.service;

import com.primewave.ott.common.exception.BadRequestException;
import com.primewave.ott.common.exception.ResourceNotFoundException;
import com.primewave.ott.subscription.dto.*;
import com.primewave.ott.subscription.entity.*;
import com.primewave.ott.subscription.mapper.SubscriptionMapper;
import com.primewave.ott.subscription.repository.PaymentRepository;
import com.primewave.ott.subscription.repository.SubscriptionRepository;
import com.primewave.ott.user.entity.User;
import com.razorpay.Order;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PaymentRepository paymentRepository;
    private final PlanService planService;
    private final RazorpayService razorpayService;

    // Step 1: User picks a plan → create Razorpay order
    @Transactional
    public RazorpayOrderResponse createOrder(User user, CreateSubscriptionRequest request) {
        // Check if user already has active subscription
        subscriptionRepository.findByUserIdAndStatus(user.getId(), SubscriptionStatus.ACTIVE)
                .ifPresent(sub -> {
                    throw new BadRequestException("You already have an active subscription. Cancel it before subscribing to a new plan.");
                });

        Plan plan = planService.getOrThrow(request.getPlanId());

        if (!plan.getIsActive()) {
            throw new BadRequestException("This plan is no longer available");
        }

        // Create Razorpay order
        Order razorpayOrder;
        try {
            razorpayOrder = razorpayService.createOrder(
                    plan.getPricePaise(),
                    plan.getCurrency(),
                    "pw_" + user.getId() + "_" + System.currentTimeMillis()
            );
        } catch (RazorpayException e) {
            throw new RuntimeException("Failed to create payment order: " + e.getMessage());
        }

        String razorpayOrderId = razorpayOrder.get("id");

        // Create subscription in PENDING state
        Subscription subscription = Subscription.builder()
                .user(user)
                .plan(plan)
                .status(SubscriptionStatus.PENDING)
                .razorpayOrderId(razorpayOrderId)
                .build();

        Subscription saved = subscriptionRepository.save(subscription);

        return RazorpayOrderResponse.builder()
                .subscriptionId(saved.getId())
                .razorpayOrderId(razorpayOrderId)
                .razorpayKeyId(razorpayService.getKeyId())
                .amountPaise(plan.getPricePaise())
                .currency(plan.getCurrency())
                .planName(plan.getName())
                .build();
    }

    // Step 2: User completes payment on frontend → verify signature → activate
    @Transactional
    public SubscriptionResponse verifyAndActivate(User user, PaymentVerificationRequest request) {
        // Verify Razorpay signature
        boolean isValid = razorpayService.verifyPaymentSignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature()
        );

        if (!isValid) {
            throw new BadRequestException("Payment verification failed. Invalid signature.");
        }

        Subscription subscription = subscriptionRepository
                .findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found for this order"));

        // Activate subscription
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime periodEnd = subscription.getPlan().getBillingInterval() == BillingInterval.MONTHLY
                ? now.plusMonths(1)
                : now.plusYears(1);

        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setRazorpayPaymentId(request.getRazorpayPaymentId());
        subscription.setCurrentPeriodStart(now);
        subscription.setCurrentPeriodEnd(periodEnd);
        subscriptionRepository.save(subscription);

        // Record successful payment
        Payment payment = Payment.builder()
                .subscription(subscription)
                .amountPaise(subscription.getPlan().getPricePaise())
                .currency(subscription.getPlan().getCurrency())
                .status(PaymentStatus.SUCCESS)
                .razorpayPaymentId(request.getRazorpayPaymentId())
                .razorpayOrderId(request.getRazorpayOrderId())
                .build();
        paymentRepository.save(payment);

        log.info("Subscription activated for userId: {}, planId: {}",
                user.getId(), subscription.getPlan().getId());

        return SubscriptionMapper.toSubscriptionResponse(subscription);
    }

    // Cancel subscription
    @Transactional
    public SubscriptionResponse cancel(User user) {
        Subscription subscription = subscriptionRepository
                .findByUserIdAndStatus(user.getId(), SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active subscription found"));

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscriptionRepository.save(subscription);

        log.info("Subscription cancelled for userId: {}", user.getId());

        return SubscriptionMapper.toSubscriptionResponse(subscription);
    }

    // Get current subscription
    public SubscriptionResponse getCurrentSubscription(User user) {
        Subscription subscription = subscriptionRepository
                .findByUserIdAndStatus(user.getId(), SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active subscription found"));
        return SubscriptionMapper.toSubscriptionResponse(subscription);
    }

    // Get subscription history
    public List<SubscriptionResponse> getHistory(User user) {
        return subscriptionRepository.findByUserId(user.getId()).stream()
                .map(SubscriptionMapper::toSubscriptionResponse)
                .collect(Collectors.toList());
    }

    // Get payment history
    public List<PaymentResponse> getPaymentHistory(User user) {
        return paymentRepository
                .findBySubscriptionUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(SubscriptionMapper::toPaymentResponse)
                .collect(Collectors.toList());
    }

    // Check if user has active subscription (used by playback module)
    public boolean hasActiveSubscription(Long userId) {
        return subscriptionRepository
                .findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .isPresent();
    }
}