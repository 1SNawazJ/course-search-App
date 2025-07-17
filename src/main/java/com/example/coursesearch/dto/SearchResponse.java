package com.example.coursesearch.dto;

import com.example.coursesearch.document.CourseDocument;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {
    private long total;
    private List<CourseDocument> courses;
    private int page;
    private int size;
    private int totalPages;
    
    public SearchResponse(long total, List<CourseDocument> courses, int page, int size) {
        this.total = total;
        this.courses = courses;
        this.page = page;
        this.size = size;
        this.totalPages = (int) Math.ceil((double) total / size);
    }
}