package com.example.coursesearch.controller;

import com.example.coursesearch.document.CourseDocument;
import com.example.coursesearch.dto.SearchRequest;
import com.example.coursesearch.dto.SearchResponse;
import com.example.coursesearch.service.CourseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class CourseController {

    private final CourseService courseService;

    @GetMapping("/search")
    public ResponseEntity<SearchResponse> searchCourses(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) CourseDocument.CourseType type,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(defaultValue = "upcoming") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Search request - q: {}, category: {}, type: {}, minAge: {}, maxAge: {}, minPrice: {}, maxPrice: {}, startDate: {}, sort: {}, page: {}, size: {}", 
                q, category, type, minAge, maxAge, minPrice, maxPrice, startDate, sort, page, size);

        SearchRequest request = new SearchRequest(q, category, type, minAge, maxAge, minPrice, maxPrice, startDate, sort, page, size);
        SearchResponse response = courseService.searchCourses(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search/suggest")
    public ResponseEntity<List<String>> suggestTitles(@RequestParam String q) {
        log.info("Autocomplete request for: {}", q);
        
        List<String> suggestions = courseService.suggestTitles(q);
        return ResponseEntity.ok(suggestions);
    }

    

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Course Search API is running!");
    }
}