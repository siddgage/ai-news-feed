package com.inshots.news.feed.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import static lombok.AccessLevel.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = PRIVATE)
public class SourceRequestDto {
    @NotBlank(message = "Source name cannot be blank")
    @Size(min = 2, max = 200, message = "Source name must be between 2 and 200 characters")
    String source;

    @Min(value = 1, message = "Limit must be at least 1")
    Integer limit;

    Boolean exactMatch;
}
