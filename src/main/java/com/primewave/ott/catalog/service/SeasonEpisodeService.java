package com.primewave.ott.catalog.service;

import com.primewave.ott.catalog.dto.EpisodeRequest;
import com.primewave.ott.catalog.dto.SeasonRequest;
import com.primewave.ott.catalog.dto.SeasonResponse;
import com.primewave.ott.catalog.entity.Content;
import com.primewave.ott.catalog.entity.Episode;
import com.primewave.ott.catalog.entity.Season;
import com.primewave.ott.catalog.mapper.CatalogMapper;
import com.primewave.ott.catalog.repository.ContentRepository;
import com.primewave.ott.catalog.repository.EpisodeRepository;
import com.primewave.ott.catalog.repository.SeasonRepository;
import com.primewave.ott.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing seasons and episodes related to content.
 */
@Service
@RequiredArgsConstructor
public class SeasonEpisodeService {

        /**
         * Repository for accessing season data.
         * Call methods on this repository to perform CRUD operations on Season entities.
         * The object of this class is injected via constructor injection, thanks to the @RequiredArgsConstructor annotation.
         */
        private final SeasonRepository seasonRepository;
        private final EpisodeRepository episodeRepository;
        private final ContentRepository contentRepository;

        /**
         * Adds a new season to the specified content based on the provided request data.
         *
         * @param contentId the ID of the content to which the season will be added
         * @param request   the SeasonRequest containing the details of the season to be created
         * @return the created SeasonResponse DTO
         * @throws ResourceNotFoundException if the content with the specified ID does not exist
         */
        public SeasonResponse addSeason(Long contentId, SeasonRequest request) {
                
                Content content = contentRepository.findById(contentId).orElseThrow(() -> new ResourceNotFoundException("Content not found: " + contentId));

                Season season = Season.builder()
                .content(content)
                .seasonNumber(request.getSeasonNumber())
                .title(request.getTitle())
                .build();

                Season saved = seasonRepository.save(season);
                return CatalogMapper.toSeasonResponse(saved, List.of());
        }

        /**
         * Retrieves all seasons for the specified content, along with their associated episodes.
         *
         * @param contentId the ID of the content to retrieve seasons for
         * @return a list of SeasonResponse DTOs representing the seasons and their episodes
         * @throws ResourceNotFoundException if the content with the specified ID does not exist
         */
        public List<SeasonResponse> getSeasonsForContent(Long contentId) {
                List<Season> seasons = seasonRepository.findByContentIdOrderBySeasonNumberAsc(contentId);
                return seasons.stream()
                .map(season -> CatalogMapper.toSeasonResponse( season,episodeRepository.findBySeasonIdOrderByEpisodeNumberAsc(season.getId()) ))
                .collect(Collectors.toList());
        }

        /**
         * Adds a new episode to the specified season based on the provided request data.
         *
         * @param seasonId the ID of the season to which the episode will be added
         * @param request  the EpisodeRequest containing the details of the episode to be created
         * @throws ResourceNotFoundException if the season with the specified ID does not exist
         */
        public void addEpisode(Long seasonId, EpisodeRequest request) {

                Season season = seasonRepository.findById(seasonId).orElseThrow(() -> new ResourceNotFoundException("Season not found: " + seasonId));
                        
                Episode episode = Episode.builder()
                        .season(season)
                        .episodeNumber(request.getEpisodeNumber())
                        .title(request.getTitle())
                        .description(request.getDescription())
                        .durationSeconds(request.getDurationSeconds())
                        .thumbnailUrl(request.getThumbnailUrl())
                        .build();

                episodeRepository.save(episode);
        }

        /**
         * Deletes the season with the specified ID from the repository.
         *
         * @param seasonId the ID of the season to be deleted
         * @throws ResourceNotFoundException if the season with the specified ID does not exist
         */
        public void deleteSeason(Long seasonId) {
                Season season = seasonRepository.findById(seasonId) .orElseThrow(() -> new ResourceNotFoundException("Season not found: " + seasonId)); 
                seasonRepository.delete(season);
        }

        /**
         * Deletes the episode with the specified ID from the repository.
         *
         * @param episodeId the ID of the episode to be deleted
         * @throws ResourceNotFoundException if the episode with the specified ID does not exist
         */
        public void deleteEpisode(Long episodeId) {
                Episode episode = episodeRepository.findById(episodeId).orElseThrow(() -> new ResourceNotFoundException("Episode not found: " + episodeId));        
                episodeRepository.delete(episode);
        }
}