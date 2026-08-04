package com.primewave.ott.catalog.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.primewave.ott.common.response.ApiResponse;


@RestController
@RequestMapping("/api/catalog/**")
public class CatalogtestController {

    @GetMapping("/test")
    public ResponseEntity<ApiResponse<String>> test() {
        
        String test = "Test successful";
        ApiResponse<String> response = new ApiResponse<>(true, test, "Subscription Controller Initialized Successfully");
        return new ResponseEntity<>(response, HttpStatus.OK);
    } 
}
