package com.inshots.news.feed.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScoreRequestDto {
    @DecimalMin(value = "0.0", message = "Minimum score must be between 0.0 and 1.0")
    @DecimalMax(value = "1.0", message = "Minimum score must be between 0.0 and 1.0")
    Double minScore;

    @Min(value = 1, message = "Limit must be at least 1")
    Integer limit;
}
