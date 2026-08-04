package com.primewave.ott.catalog.dto;

import com.primewave.ott.catalog.entity.ContentStatus;
import com.primewave.ott.catalog.entity.ContentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

/**
 *          
 * ContentResponse
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentResponse {

    /**
     * ContentResponse
     */
    private Long id;
    private String title;
    private String description;
    private ContentType type;
    private Integer releaseYear;
    private String posterUrl;
    private String backdropUrl;
    private String trailerUrl;
    private String ageRating;
    private ContentStatus status;
    private BigDecimal avgRating;
    private Set<GenreResponse> genres;
}