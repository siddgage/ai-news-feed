package com.inshots.news.feed.repository;

import com.inshots.news.feed.entity.NewsArticle;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewsArticleRepository extends JpaRepository<NewsArticle, String>, JpaSpecificationExecutor<NewsArticle> {
    List<NewsArticle> findDistinctByArticleCategories_Category_NameIgnoreCaseOrderByPublicationDateDesc(String categoryName);

    List<NewsArticle> findByRelevanceScoreGreaterThanEqualOrderByRelevanceScoreDesc(Double minScore);

    @Query("SELECT n FROM NewsArticle n WHERE n.relevanceScore >= :minScore ORDER BY n.relevanceScore DESC LIMIT :limit")
    List<NewsArticle> findTopArticlesByRelevanceScore(Double minScore, Integer limit);

    List<NewsArticle> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByRelevanceScoreDescPublicationDateDesc(
            String keyword1, String keyword2, Pageable pageable);

    List<NewsArticle> findBySourceNameIgnoreCaseOrderByPublicationDateDesc(String sourceName, Pageable pageable);

    List<NewsArticle> findBySourceNameContainingIgnoreCaseOrderByPublicationDateDesc(String sourceName, Pageable pageable);

    @Query("SELECT DISTINCT na.sourceName FROM NewsArticle na ORDER BY na.sourceName")
    List<String> findAllDistinctSources();

    @Query("SELECT na.sourceName, COUNT(na) FROM NewsArticle na GROUP BY na.sourceName ORDER BY COUNT(na) DESC")
    List<Object[]> getArticleCountBySource();

    @Query(value = """
           SELECT na.*,
           ST_Distance(na.location, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)) as distance_m
           FROM news_articles na
           WHERE na.location IS NOT NULL
           AND ST_DWithin(na.location, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326), :radiusKm * 1000)
           ORDER BY distance_m ASC
           LIMIT :limit
           """,
            nativeQuery = true)
    List<Object[]> findArticlesNearLocationWithDistance(@Param("latitude") Double latitude,@Param("longitude") Double longitude,
                                                        @Param("radiusKm") Double radiusKm, Integer limit);

    @Query(value = """
            SELECT na.*,
            (6371 * acos(cos(radians(:latitude)) * cos(radians(na.latitude)) *
            cos(radians(na.longitude) - radians(:longitude)) *
            sin(radians(:latitude)) * sin(radians(na.latitude)))) AS distance_km
            FROM news_articles na
            WHERE na.latitude IS NOT NULL AND na.longitude IS NOT NULL
            HAVING distance_km <= :radiusKm
            ORDER BY distance_km ASC
            LIMIT :limit
            """,
            nativeQuery = true)
    List<Object[]> findArticlesNearLocationHaversine(Double latitude, Double longitude, Double radiusKm, Integer limit);

    @Query("SELECT na FROM NewsArticle na " +
            "WHERE na.latitude BETWEEN :latMin AND :latMax " +
            "AND na.longitude BETWEEN :lonMin AND :lonMax " +
            "ORDER BY na.relevanceScore DESC")
    List<NewsArticle> findArticlesInBoundingBox(Double latMin, Double latMax, Double lonMin, Double lonMax);
}
