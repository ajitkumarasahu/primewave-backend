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

    /**
     * The title of the content.
     * <p>
     * This field is mandatory and cannot be blank.
     * Examples:
     * "Inception", "Stranger Things"
     */
    @NotBlank(message = "Title is required")
    private String title;

    /**
     * The description or synopsis of the content.
     * <p>
     * This field is mandatory and cannot be blank.
     * It provides detailed information about the movie or series.
     */
    @NotBlank(message = "Description is required")
    private String description;

    /**
     * The type of content.
     * <p>
     * Specifies whether the content is a Movie or a Series.
     * This field is mandatory.
     * Example values:
     * MOVIE, SERIES
     */
    @NotNull(message = "Type is required")
    private ContentType type;

    /**
     * The year the content was released.
     * <p>
     * This field is mandatory and represents the official
     * release year of the movie or series.
     * Example:
     * 2025
     */
    @NotNull(message = "Release year is required")
    private Integer releaseYear;

    /**
     * URL of the content's poster image.
     * <p>
     * Stores the location of the poster displayed
     * in listings and search results.
     * Example:
     * https://example.com/posters/movie.jpg
     */
    private String posterUrl;

    /**
     * URL of the backdrop image.
     * <p>
     * Used as the background banner or cover image
     * for the content details page.
     */
    private String backdropUrl;

    /**
     * URL of the official trailer.
     * <p>
     * Typically links to a trailer hosted on platforms
     * such as YouTube or Vimeo.
     */
    private String trailerUrl;

    /**
     * Age rating assigned to the content.
     * <p>
     * Indicates the recommended audience age.
     * Example values:
     * U, U/A 13+, U/A 16+, A, PG-13, R
     */
    private String ageRating;

    /**
     * Collection of genre IDs associated with the content.
     * <p>
     * Each ID references an existing Genre entity.
     * A movie or series can belong to multiple genres.
     * Example:
     * [1, 3, 5]
     */
    private Set<Long> genreIds;
}