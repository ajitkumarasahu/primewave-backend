package com.primewave.ott.subscription.controller;

import com.primewave.ott.common.response.ApiResponse;
import com.primewave.ott.subscription.dto.CreatePlanRequest;
import com.primewave.ott.subscription.dto.PlanResponse;
import com.primewave.ott.subscription.service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/plans")
@RequiredArgsConstructor
public class AdminPlanController {

    private final PlanService planService;

    @PostMapping
    public ResponseEntity<ApiResponse<PlanResponse>> create(
        @Valid @RequestBody CreatePlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success("Plan created Successfully", planService.create(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PlanResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("All plans fetched Successfully", planService.getAll()));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<PlanResponse>> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Plan deactivated Successfully", planService.deactivate(id)));
    }
}