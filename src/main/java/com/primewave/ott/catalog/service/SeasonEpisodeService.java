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

@Service
@RequiredArgsConstructor
public class SeasonEpisodeService {

        private final SeasonRepository seasonRepository;
        private final EpisodeRepository episodeRepository;
        private final ContentRepository contentRepository;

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

        public List<SeasonResponse> getSeasonsForContent(Long contentId) {
                List<Season> seasons = seasonRepository.findByContentIdOrderBySeasonNumberAsc(contentId);
                return seasons.stream()
                .map(season -> CatalogMapper.toSeasonResponse( season,episodeRepository.findBySeasonIdOrderByEpisodeNumberAsc(season.getId()) ))
                .collect(Collectors.toList());
        }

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

        public void deleteSeason(Long seasonId) {
                Season season = seasonRepository.findById(seasonId) .orElseThrow(() -> new ResourceNotFoundException("Season not found: " + seasonId)); 
                seasonRepository.delete(season);
        }

        public void deleteEpisode(Long episodeId) {
                Episode episode = episodeRepository.findById(episodeId).orElseThrow(() -> new ResourceNotFoundException("Episode not found: " + episodeId));        
                episodeRepository.delete(episode);
        }
}