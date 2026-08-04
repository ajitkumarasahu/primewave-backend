package com.primewave.ott.catalog.repository;

import com.primewave.ott.catalog.entity.Season;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeasonRepository extends JpaRepository<Season, Long> {

    /**
     * Finds all seasons for a given content, ordered by season number in ascending order.
     *
     * @param contentId the ID of the content to retrieve seasons for
     * @return a list of Season entities belonging to the specified content, ordered by season number
     */
    List<Season> findByContentIdOrderBySeasonNumberAsc(Long contentId);
}