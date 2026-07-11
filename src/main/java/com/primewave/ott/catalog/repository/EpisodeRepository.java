package com.primewave.ott.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

//import com.primewave.ott.catalog.dto.Episode;
import com.primewave.ott.catalog.entity.Episode;

import java.util.List;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {
    List<Episode> findBySeasonIdOrderByEpisodeNumberAsc(Long seasonId);
}