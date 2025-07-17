package com.example.coursesearch.config;

import com.example.coursesearch.document.CourseDocument;
import com.example.coursesearch.service.CourseService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final CourseService courseService;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting data loading process...");

        // Check if data already exists
        long existingCourses = courseService.countCourses();
        if (existingCourses > 0) {
            log.info("Found {} existing courses. Skipping data load.", existingCourses);
            return;
        }

        try {
            // Load sample data from JSON file
            List<CourseDocument> courses = loadSampleData();

            // Save to Elasticsearch
            courseService.saveAllCourses(courses);

            log.info("Successfully loaded {} courses into Elasticsearch", courses.size());

        } catch (Exception e) {
            log.error("Failed to load sample data: {}", e.getMessage(), e);
            throw e;
        }
    }

    private List<CourseDocument> loadSampleData() throws IOException {
        log.info("Loading sample data from sample-courses.json");

        ClassPathResource resource = new ClassPathResource("sample-courses.json");

        // Configure the injected ObjectMapper to handle LocalDateTime
        objectMapper.registerModule(new JavaTimeModule());

        // Read JSON file and convert to CourseDocument objects
        List<CourseDocument> courses = objectMapper.readValue(
                resource.getInputStream(),
                new TypeReference<List<CourseDocument>>() {}
        );

        log.info("Loaded {} courses from JSON file", courses.size());
        return courses;
    }
}