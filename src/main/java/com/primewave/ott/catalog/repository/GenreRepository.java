package com.primewave.ott.catalog.repository;

import com.primewave.ott.catalog.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Long> {

    /**
     * Checks if a genre with the specified name exists, ignoring case.
     *
     * @param name the name of the genre to check for existence
     * @return true if a genre with the specified name exists, false otherwise
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Finds a genre by its name, ignoring case.
     *
     * @param name the name of the genre to find
     * @return an Optional containing the genre if found, or empty if not found
     */
    Optional<Genre> findByNameIgnoreCase(String name);
}