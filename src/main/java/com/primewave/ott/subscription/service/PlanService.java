package com.primewave.ott.subscription.service;

import com.primewave.ott.common.exception.ResourceNotFoundException;
import com.primewave.ott.subscription.dto.CreatePlanRequest;
import com.primewave.ott.subscription.dto.PlanResponse;
import com.primewave.ott.subscription.entity.Plan;
import com.primewave.ott.subscription.mapper.SubscriptionMapper;
import com.primewave.ott.subscription.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;

    // Admin: create a plan
    public PlanResponse create(CreatePlanRequest request) {
        Plan plan = Plan.builder()
                .name(request.getName())
                .description(request.getDescription())
                .pricePaise(request.getPricePaise())
                .billingInterval(request.getBillingInterval())
                .maxQuality(request.getMaxQuality())
                .maxScreens(request.getMaxScreens())
                .isActive(true)
                .build();
        return SubscriptionMapper.toPlanResponse(planRepository.save(plan));
    }

    // Admin: deactivate a plan
    public PlanResponse deactivate(Long planId) {
        Plan plan = getOrThrow(planId);
        plan.setIsActive(false);
        return SubscriptionMapper.toPlanResponse(planRepository.save(plan));
    }

    // Admin: get all plans
    public List<PlanResponse> getAll() {
        return planRepository.findAll().stream()
                .map(SubscriptionMapper::toPlanResponse)
                .collect(Collectors.toList());
    }

    // Public: get only active plans
    public List<PlanResponse> getActivePlans() {
        return planRepository.findByIsActiveTrue().stream()
                .map(SubscriptionMapper::toPlanResponse)
                .collect(Collectors.toList());
    }

    public Plan getOrThrow(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + planId));
    }
}