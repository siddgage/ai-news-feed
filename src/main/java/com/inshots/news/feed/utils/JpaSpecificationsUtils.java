package com.inshots.news.feed.utils;

import com.inshots.news.feed.entity.NewsArticle;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class JpaSpecificationsUtils {

    private JpaSpecificationsUtils() {
        //util class
    }

    public static Specification<NewsArticle> getSearchQuerySpecificationForMultipleValues(List<String> keywords) {
        return (root, query, criteriaBuilder) -> {
            if (keywords == null || keywords.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            List<Predicate> predicates = new ArrayList<>(keywords.size() * 2);

            for (String keyword : keywords) {
                String pattern = "%" + keyword.toLowerCase() + "%";
                Predicate titleMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")), pattern);
                Predicate descMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")), pattern);

                predicates.add(criteriaBuilder.or(titleMatch, descMatch));
            }

            return criteriaBuilder.or(predicates.toArray(new Predicate[0]));
        };
    }
}
