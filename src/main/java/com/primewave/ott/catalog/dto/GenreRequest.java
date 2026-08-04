package com.primewave.ott.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GenreRequest {

    /**
     * The name of the genre.
     * <p>
     * This field is mandatory and cannot be blank.
     * Example:
     * "Action", "Comedy", "Drama"
     */
    @NotBlank(message = "Genre name is required")
    private String name;
}