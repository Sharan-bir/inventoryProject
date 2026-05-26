package com.Synergy.synergy.dto.Category;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CategoryResponse {

    private Long id;
    private String name;
    private LocalDateTime createdAt;
}