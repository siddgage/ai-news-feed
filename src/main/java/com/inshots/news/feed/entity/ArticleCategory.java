package com.inshots.news.feed.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "article_categories", uniqueConstraints = @UniqueConstraint(name = "uk_article_category",
        columnNames = {"article_id", "category_id"}),
        indexes = {@Index(name = "idx_article_category_article", columnList = "article_id"),
                @Index(name = "idx_article_category_category", columnList = "category_id")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ArticleCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    NewsArticle article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    Category category;

    @CreationTimestamp
    @Column(name = "created_at")
    LocalDateTime createdAt;
}
