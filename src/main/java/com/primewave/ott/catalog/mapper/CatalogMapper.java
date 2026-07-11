package com.primewave.ott.catalog.mapper;

import com.primewave.ott.catalog.dto.*;
import com.primewave.ott.catalog.entity.Content;
import com.primewave.ott.catalog.entity.Episode;
import com.primewave.ott.catalog.entity.Genre;
import com.primewave.ott.catalog.entity.Season;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CatalogMapper {

    public static GenreResponse toGenreResponse(Genre genre) {
        return GenreResponse.builder().id(genre.getId()).name(genre.getName()).build();
    }

    public static ContentResponse toContentResponse(Content content) {

        Set<GenreResponse> genreResponses = content.getGenres().stream().map(CatalogMapper::toGenreResponse).collect(Collectors.toSet());
        return ContentResponse.builder()
            .id(content.getId())
            .title(content.getTitle())
            .description(content.getDescription())
            .type(content.getType())
            .releaseYear(content.getReleaseYear())
            .posterUrl(content.getPosterUrl())
            .backdropUrl(content.getBackdropUrl())
            .trailerUrl(content.getTrailerUrl())
            .ageRating(content.getAgeRating())
            .status(content.getStatus())
            .avgRating(content.getAvgRating())
            .genres(genreResponses)
            .build();
    }

    public static EpisodeResponse toEpisodeResponse(Episode episode) {
        return EpisodeResponse.builder()
            .id(episode.getId())
            .episodeNumber(episode.getEpisodeNumber())
            .title(episode.getTitle())
            .description(episode.getDescription())
            .durationSeconds(episode.getDurationSeconds())
            .thumbnailUrl(episode.getThumbnailUrl())
            .build();
    }

    public static SeasonResponse toSeasonResponse(Season season, List<Episode> episodes) {
        return SeasonResponse.builder()
            .id(season.getId())
            .seasonNumber(season.getSeasonNumber())
            .title(season.getTitle())
            .episodes(episodes.stream().map(CatalogMapper::toEpisodeResponse).collect(Collectors.toList()))
            .build();
    }
}