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

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    public GenreResponse create(GenreRequest request) {
        
        if (genreRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BadRequestException("Genre already exists: " + request.getName());
        }
        Genre genre = Genre.builder().name(request.getName()).build();
        return CatalogMapper.toGenreResponse(genreRepository.save(genre));
    }

    public List<GenreResponse> getAll() {

        return genreRepository.findAll().stream().map(CatalogMapper::toGenreResponse).collect(Collectors.toList());        
    }

    public GenreResponse update(Long id, GenreRequest request) {

        Genre genre = genreRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Genre not found: " + id));     
        genre.setName(request.getName());
        return CatalogMapper.toGenreResponse(genreRepository.save(genre));
    }

    public void delete(Long id) {
        
        Genre genre = genreRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Genre not found: " + id)); 
        genreRepository.delete(genre);
    }
}