package com.primewave.ott.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GenreRequest {
    @NotBlank(message = "Genre name is required")
    private String name;
}