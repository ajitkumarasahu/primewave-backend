package com.primewave.ott.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

//import com.primewave.ott.catalog.dto.Episode;
import com.primewave.ott.catalog.entity.Episode;

import java.util.List;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {

    /**
     * Finds all episodes for a given season, ordered by episode number in ascending order.
     *
     * @param seasonId the ID of the season to retrieve episodes for
     * @return a list of Episode entities belonging to the specified season, ordered by episode number
     */
    List<Episode> findBySeasonIdOrderByEpisodeNumberAsc(Long seasonId);
}