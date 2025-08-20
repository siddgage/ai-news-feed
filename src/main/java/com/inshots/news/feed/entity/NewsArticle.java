package com.inshots.news.feed.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "news_articles", indexes = {
        @Index(name = "idx_article_source", columnList = "source_name"),
        @Index(name = "idx_article_publication_date", columnList = "publication_date"),
        @Index(name = "idx_article_relevance_score", columnList = "relevance_score"),
        @Index(name = "idx_article_location", columnList = "location")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NewsArticle {

    @Id
    @Column(name = "id", length = 36)
    String id;

    @Column(name = "title", nullable = false, length = 500)
    String title;

    @Column(name = "description", columnDefinition = "TEXT")
    String description;

    @Column(name = "url", nullable = false, length = 1000)
    String url;

    @Column(name = "publication_date", nullable = false)
    LocalDateTime publicationDate;

    @Column(name = "source_name", nullable = false, length = 100)
    String sourceName;

    @Column(name = "relevance_score", nullable = false)
    Double relevanceScore;

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    List<ArticleCategory> articleCategories = new ArrayList<>();

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    List<UserInteraction> userInteractions = new ArrayList<>();

    @Column(name = "latitude")
    Double latitude;

    @Column(name = "longitude")
    Double longitude;

    @Column(name = "location", columnDefinition = "geometry(Point,4326)")
    Point location;

    @Column(name = "llm_summary", columnDefinition = "TEXT")
    String llmSummary;

    @CreationTimestamp
    @Column(name = "created_at")
    LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    LocalDateTime updatedAt;
}
