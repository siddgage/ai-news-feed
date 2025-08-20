package com.inshots.news.dataimporter.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inshots.news.dataimporter.dto.NewsArticleJsonDto;
import com.inshots.news.feed.entity.ArticleCategory;
import com.inshots.news.feed.entity.Category;
import com.inshots.news.feed.entity.NewsArticle;
import com.inshots.news.feed.repository.CategoryRepository;
import com.inshots.news.feed.repository.NewsArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataImportService {

    private final NewsArticleRepository newsArticleRepository;
    private final CategoryRepository categoryRepository;
    private final ObjectMapper objectMapper;
    private final GeometryFactory geometryFactory = new GeometryFactory();

//    @Transactional
    public void importNewsData(String fileName) {
        try {
            log.info("Starting import of news data from: {}", fileName);

            // Configure ObjectMapper for LocalDateTime
            objectMapper.registerModule(new JavaTimeModule());

            // Read JSON file from classpath
            ClassPathResource resource = new ClassPathResource(fileName);
            InputStream inputStream = resource.getInputStream();

            // Parse JSON to DTO list
            List<NewsArticleJsonDto> newsDataList = objectMapper.readValue(
                    inputStream, new TypeReference<>() {
                    });

            log.info("Found {} articles to import", newsDataList.size());

            int imported = 0;
            int skipped = 0;

            for (NewsArticleJsonDto dto : newsDataList) {
                try {
                    if (newsArticleRepository.existsById(dto.getId())) {
                        log.debug("Article already exists, skipping: {}", dto.getId());
                        skipped++;
                        continue;
                    }

                    importSingleArticle(dto);
                    imported++;

                    if (imported % 100 == 0) {
                        log.info("Imported {} articles so far...", imported);
                    }

                } catch (Exception e) {
                    log.error("Error importing article {}: {}", dto.getId(), e.getMessage());
                }
            }

            log.info("Import completed. Imported: {}, Skipped: {}", imported, skipped);

        } catch (IOException e) {
            log.error("Error reading JSON file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to import news data", e);
        }
    }

    private void importSingleArticle(NewsArticleJsonDto dto) {
        // Create Point geometry if coordinates exist
        Point location = null;
        if (dto.getLatitude() != null && dto.getLongitude() != null) {
            location = geometryFactory.createPoint(
                    new Coordinate(dto.getLongitude(), dto.getLatitude())
            );
        }

        // Create NewsArticle entity
        NewsArticle article = NewsArticle.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .url(dto.getUrl())
                .publicationDate(dto.getPublicationDate())
                .sourceName(dto.getSourceName())
                .relevanceScore(dto.getRelevanceScore())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .location(location)
                .build();

        // Save article first
        article = newsArticleRepository.save(article);

        // Handle categories
        if (dto.getCategory() != null && !dto.getCategory().isEmpty()) {
            for (String categoryName : dto.getCategory()) {
                Category category = findOrCreateCategory(categoryName);

                ArticleCategory articleCategory = ArticleCategory.builder()
                        .article(article)
                        .category(category)
                        .build();

                article.getArticleCategories().add(articleCategory);
            }

            // Save with categories
            newsArticleRepository.save(article);
        }
    }

    private Category findOrCreateCategory(String categoryName) {
        Optional<Category> existingCategory = categoryRepository.findByNameIgnoreCase(categoryName);

        if (existingCategory.isPresent()) {
            return existingCategory.get();
        }

        // Create new category
        Category newCategory = Category.builder()
                .name(categoryName)
                .description("Auto-created category for: " + categoryName)
                .isActive(true)
                .build();

        return categoryRepository.save(newCategory);
    }
}
