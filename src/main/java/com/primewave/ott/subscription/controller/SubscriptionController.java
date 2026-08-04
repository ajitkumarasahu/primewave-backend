package com.primewave.ott.subscription.controller;

import com.primewave.ott.common.response.ApiResponse;
import com.primewave.ott.subscription.dto.*;
import com.primewave.ott.subscription.service.PlanService;
import com.primewave.ott.subscription.service.SubscriptionService;
import com.primewave.ott.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final PlanService planService;

    // Public — anyone can see available plans
    @GetMapping("/plans")
    public ResponseEntity<ApiResponse<List<PlanResponse>>> getActivePlans() {
        return ResponseEntity.ok(
                ApiResponse.success("Plans fetched", planService.getActivePlans())
        );
    }

    // Step 1: Create Razorpay order for chosen plan
    @PostMapping("/order")
    public ResponseEntity<ApiResponse<RazorpayOrderResponse>> createOrder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateSubscriptionRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Order created", subscriptionService.createOrder(user, request))
        );
    }

    // Step 2: Verify payment and activate subscription
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> verifyPayment(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PaymentVerificationRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Subscription activated", subscriptionService.verifyAndActivate(user, request))
        );
    }

    // Get my current subscription
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getCurrentSubscription(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(
                ApiResponse.success("Subscription fetched", subscriptionService.getCurrentSubscription(user))
        );
    }

    // Cancel my subscription
    @PostMapping("/cancel")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> cancel(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(
                ApiResponse.success("Subscription cancelled Successfully", subscriptionService.cancel(user))
        );
    }

    // My subscription history
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getHistory(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(
                ApiResponse.success("Subscription history fetched Successfully", subscriptionService.getHistory(user))
        );
    }

    // My payment history
    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentHistory(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(
                ApiResponse.success("Payment history fetched Successfully", subscriptionService.getPaymentHistory(user))
        );
    }
}