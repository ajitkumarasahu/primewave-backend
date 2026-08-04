package com.primewave.ott.playback.entity;

import com.primewave.ott.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "watch_history",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "content_id"}),
        @UniqueConstraint(columnNames = {"user_id", "episode_id"})
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WatchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // For MOVIE
    @Column(name = "content_id")
    private Long contentId;

    // For SERIES episode
    @Column(name = "episode_id")
    private Long episodeId;

    @Column(name = "progress_seconds", nullable = false)
    @Builder.Default
    private Integer progressSeconds = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean completed = false;

    @Column(name = "last_watched_at")
    private LocalDateTime lastWatchedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        lastWatchedAt = LocalDateTime.now();
    }
}