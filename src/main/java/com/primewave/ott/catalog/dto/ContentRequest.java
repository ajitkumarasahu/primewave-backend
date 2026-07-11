package com.primewave.ott.catalog.dto;

import com.primewave.ott.catalog.entity.ContentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;
/**
 * DTO for creating or updating content.
 * This class is used to transfer data between the client and server
 * when creating or updating content in the catalog.
 */
@Data
public class ContentRequest {

    @NotBlank(message = "Title is required")// The title of the content. This field is mandatory and cannot be blank.
    private String title;

    @NotBlank(message = "Description is required")// The description of the content. This field is mandatory and cannot be blank.
    private String description;

    @NotNull(message = "Type is required")// The type of the content (e.g., MOVIE, SERIES). This field is mandatory and cannot be null.
    private ContentType type;

    @NotNull(message = "Release year is required")// The year the content was released. This field is mandatory and cannot be null.
    
    private Integer releaseYear;
    private String posterUrl;
    private String backdropUrl;
    private String trailerUrl;
    private String ageRating;
    private Set<Long> genreIds;
}