package com.primewave.ott.subscription.webhook;

import com.primewave.ott.subscription.entity.*;
import com.primewave.ott.subscription.repository.PaymentRepository;
import com.primewave.ott.subscription.repository.SubscriptionRepository;
import com.primewave.ott.subscription.service.RazorpayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/webhook/razorpay")
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookController {

    private final RazorpayService razorpayService;
    private final SubscriptionRepository subscriptionRepository;
    private final PaymentRepository paymentRepository;

    @PostMapping
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String signature) {

        // Verify webhook signature first
        if (!razorpayService.verifyWebhookSignature(payload, signature)) {
            log.warn("Invalid Razorpay webhook signature received");
            return ResponseEntity.badRequest().body("Invalid signature");
        }

        JSONObject event = new JSONObject(payload);
        String eventType = event.getString("event");

        log.info("Razorpay webhook received: {}", eventType);

        switch (eventType) {
            case "payment.captured" -> handlePaymentCaptured(event);
            case "payment.failed"   -> handlePaymentFailed(event);
            case "subscription.charged" -> handleSubscriptionCharged(event);
            case "subscription.cancelled" -> handleSubscriptionCancelled(event);
            default -> log.info("Unhandled webhook event: {}", eventType);
        }

        return ResponseEntity.ok("OK");
    }

    private void handlePaymentCaptured(JSONObject event) {
        JSONObject payment = event.getJSONObject("payload")
            .getJSONObject("payment").getJSONObject("entity");
        String orderId = payment.getString("order_id");
        String paymentId = payment.getString("id");

        subscriptionRepository.findByRazorpayOrderId(orderId).ifPresent(sub -> {
            sub.setStatus(SubscriptionStatus.ACTIVE);
            sub.setRazorpayPaymentId(paymentId);
            sub.setCurrentPeriodStart(LocalDateTime.now());
            sub.setCurrentPeriodEnd(
            sub.getPlan().getBillingInterval() == BillingInterval.MONTHLY
            ? LocalDateTime.now().plusMonths(1)
            : LocalDateTime.now().plusYears(1)
        );
            subscriptionRepository.save(sub);
            log.info("Subscription activated via webhook for orderId: {}", orderId);
        });
    }

    private void handlePaymentFailed(JSONObject event) {
        JSONObject payment = event.getJSONObject("payload")
            .getJSONObject("payment").getJSONObject("entity");
        String orderId = payment.optString("order_id");
        String errorDesc = payment.optString("error_description", "Payment failed");

        subscriptionRepository.findByRazorpayOrderId(orderId).ifPresent(sub -> {
            sub.setStatus(SubscriptionStatus.PAST_DUE);
            subscriptionRepository.save(sub);

            // Record failed payment
            Payment failedPayment = Payment.builder()
                .subscription(sub)
                .amountPaise(sub.getPlan().getPricePaise())
                .currency(sub.getPlan().getCurrency())
                .status(PaymentStatus.FAILED)
                .razorpayOrderId(orderId)
                .failureReason(errorDesc)
                .build();
            paymentRepository.save(failedPayment);

            log.warn("Payment failed for orderId: {}, reason: {}", orderId, errorDesc);
        });
    }

    private void handleSubscriptionCharged(JSONObject event) {
        // Handles auto-renewal billing via Razorpay subscriptions
        JSONObject sub = event.getJSONObject("payload")
            .getJSONObject("subscription").getJSONObject("entity");
        String subscriptionId = sub.getString("id");

        subscriptionRepository.findByRazorpaySubscriptionId(subscriptionId).ifPresent(s -> {
            s.setCurrentPeriodEnd(
            s.getPlan().getBillingInterval() == BillingInterval.MONTHLY
                ? s.getCurrentPeriodEnd().plusMonths(1)
                : s.getCurrentPeriodEnd().plusYears(1)
            );
            subscriptionRepository.save(s);
            log.info("Subscription renewed for subscriptionId: {}", subscriptionId);
        });
    }

    private void handleSubscriptionCancelled(JSONObject event) {
        JSONObject sub = event.getJSONObject("payload")
            .getJSONObject("subscription").getJSONObject("entity");
        String subscriptionId = sub.getString("id");

        subscriptionRepository.findByRazorpaySubscriptionId(subscriptionId).ifPresent(s -> {
            s.setStatus(SubscriptionStatus.CANCELLED);
            subscriptionRepository.save(s);
            log.info("Subscription cancelled via webhook: {}", subscriptionId);
        });
    }
}