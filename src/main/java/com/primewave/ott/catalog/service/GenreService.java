package com.primewave.ott.catalog.service;

import com.primewave.ott.catalog.dto.GenreRequest;
import com.primewave.ott.catalog.dto.GenreResponse;
import com.primewave.ott.catalog.entity.Genre;
import com.primewave.ott.catalog.mapper.CatalogMapper;
import com.primewave.ott.catalog.repository.GenreRepository;
import com.primewave.ott.common.exception.BadRequestException;
import com.primewave.ott.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing genre-related operations.
 */
@Service
@RequiredArgsConstructor
public class GenreService {

    /**
     * Repository for accessing genre data.
     * Call methods on this repository to perform CRUD operations on Genre entities.
     * The object of this class is injected via constructor injection, thanks to the @RequiredArgsConstructor annotation.
     */
    private final GenreRepository genreRepository;

    /**
     * Creates a new genre based on the provided request data.
     *
     * @param request the GenreRequest containing the details of the genre to be created
     * @return the created GenreResponse DTO
     * @throws BadRequestException if a genre with the specified name already exists
     */
    public GenreResponse create(GenreRequest request) {
        
        if (genreRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BadRequestException("Genre already exists: " + request.getName());
        }
        Genre genre = Genre.builder().name(request.getName()).build();
        return CatalogMapper.toGenreResponse(genreRepository.save(genre));
    }

    /**
     * Retrieves all genres from the repository.
     *
     * @return a list of GenreResponse DTOs representing all genres
     */
    public List<GenreResponse> getAll() {

        return genreRepository.findAll().stream().map(CatalogMapper::toGenreResponse).collect(Collectors.toList());        
    }

    /**
     * Updates an existing genre with the specified ID based on the provided request data.
     *
     * @param id      the ID of the genre to be updated
     * @param request the GenreRequest containing the updated details of the genre
     * @return the updated GenreResponse DTO
     * @throws ResourceNotFoundException if the genre with the specified ID does not exist
     */
    public GenreResponse update(Long id, GenreRequest request) {

        Genre genre = genreRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Genre not found: " + id));     
        genre.setName(request.getName());
        return CatalogMapper.toGenreResponse(genreRepository.save(genre));
    }

    /**
     * Deletes the genre with the specified ID from the repository.
     *
     * @param id the ID of the genre to be deleted
     * @throws ResourceNotFoundException if the genre with the specified ID does not exist
     */
    public void delete(Long id) {
        
        Genre genre = genreRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Genre not found: " + id)); 
        genreRepository.delete(genre);
    }
}