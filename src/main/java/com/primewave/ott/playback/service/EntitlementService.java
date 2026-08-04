package com.primewave.ott.playback.service;

import com.primewave.ott.common.exception.BadRequestException;
import com.primewave.ott.subscription.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EntitlementService {

    private final SubscriptionService subscriptionService;

    /**
     * Checks whether the user has an active subscription.
     * In a more advanced setup this would also check:
     *   - Plan quality tier vs requested content quality
     *   - Concurrent stream count vs plan.maxScreens
     *   - Geographic restrictions
     * For now we gate purely on active subscription existence.
     */
    public void checkEntitlement(Long userId) {
        boolean hasActive = subscriptionService.hasActiveSubscription(userId);
        if (!hasActive) {
            throw new BadRequestException(
                "You need an active subscription to watch this content. " +
                "Please subscribe to a PrimeWave plan."
            );
        }
        log.info("Entitlement check passed for userId: {}", userId);
    }
}