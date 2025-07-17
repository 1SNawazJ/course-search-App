package com.example.coursesearch.dto;

import com.example.coursesearch.document.CourseDocument;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchRequest {
    private String q;
    private String category;
    private CourseDocument.CourseType type;
    private Integer minAge;
    private Integer maxAge;
    private Double minPrice;
    private Double maxPrice;
    private LocalDateTime startDate;
    private String sort = "upcoming";
    private int page = 0;
    private int size = 10;

    // Helper methods
    public boolean hasTextSearch() {
        return q != null && !q.trim().isEmpty();
    }

    public boolean hasAgeFilter() {
        return minAge != null || maxAge != null;
    }

    public boolean hasPriceFilter() {
        return minPrice != null || maxPrice != null;
    }

    public boolean hasDateFilter() {
        return startDate != null;
    }
}