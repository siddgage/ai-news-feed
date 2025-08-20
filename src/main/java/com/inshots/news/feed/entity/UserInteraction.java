package com.inshots.news.feed.entity;

import com.inshots.news.feed.enums.InteractionType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_interactions", indexes = {
        @Index(name = "idx_interaction_user", columnList = "user_id"),
        @Index(name = "idx_interaction_article", columnList = "article_id"),
        @Index(name = "idx_interaction_type", columnList = "interaction_type"),
        @Index(name = "idx_interaction_timestamp", columnList = "interaction_timestamp"),
        @Index(name = "idx_interaction_location", columnList = "interaction_location")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserInteraction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    NewsArticle article;

    @Enumerated(EnumType.STRING)
    @Column(name = "interaction_type", nullable = false, length = 20)
    InteractionType interactionType;

    @Column(name = "interaction_timestamp", nullable = false)
    @CreationTimestamp
    LocalDateTime interactionTimestamp;

    @Column(name = "interaction_latitude")
    Double interactionLatitude;

    @Column(name = "interaction_longitude")
    Double interactionLongitude;

    @Column(name = "interaction_location", columnDefinition = "geometry(Point,4326)")
    Point interactionLocation;

    @Column(name = "duration_seconds")
    Integer durationSeconds;

    @Column(name = "device_type", length = 50)
    String deviceType;

    @Column(name = "ip_address", length = 45)
    String ipAddress;
}
