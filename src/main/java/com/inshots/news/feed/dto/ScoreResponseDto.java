package com.inshots.news.feed.dto;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@Builder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScoreResponseDto implements Serializable {
    Double requestedMinScore;
    Double actualHighestScore;
    Double actualLowestScore;
    Integer totalFound;
    String scoringCriteria;
}
