package com.primewave.ott.catalog.repository;

import com.primewave.ott.catalog.entity.Season;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeasonRepository extends JpaRepository<Season, Long> {
    List<Season> findByContentIdOrderBySeasonNumberAsc(Long contentId);
}