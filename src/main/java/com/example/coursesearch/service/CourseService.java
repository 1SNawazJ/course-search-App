package com.example.coursesearch.service;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch._types.FieldValue;
import com.example.coursesearch.document.CourseDocument;
import com.example.coursesearch.dto.SearchRequest;
import com.example.coursesearch.dto.SearchResponse;
import com.example.coursesearch.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;
import co.elastic.clients.json.JsonData;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {

    private final CourseRepository courseRepository;
    private final ElasticsearchOperations elasticsearchOperations;

    public SearchResponse searchCourses(SearchRequest request) {
        log.debug("Searching courses with request: {}", request);

        NativeQueryBuilder queryBuilder = new NativeQueryBuilder();
        BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();

        // Full-text search with fuzzy matching
        if (request.hasTextSearch()) {
            MultiMatchQuery multiMatchQuery = MultiMatchQuery.of(m -> m
                    .query(request.getQ())
                    .fields("title^2.0", "description")
                    .fuzziness("AUTO")
                    .operator(Operator.Or)
            );
            boolQueryBuilder.must(multiMatchQuery._toQuery());
        }

        // Category filter
        if (request.getCategory() != null) {
            TermQuery categoryQuery = TermQuery.of(t -> t
                    .field("category")
                    .value(FieldValue.of(request.getCategory()))
            );
            boolQueryBuilder.filter(categoryQuery._toQuery());
        }

        // Type filter
        if (request.getType() != null) {
            TermQuery typeQuery = TermQuery.of(t -> t
                    .field("type")
                    .value(FieldValue.of(request.getType().toString()))
            );
            boolQueryBuilder.filter(typeQuery._toQuery());
        }

        // Age range filter
        if (request.hasAgeFilter()) {
            if (request.getMinAge() != null) {
                RangeQuery maxAgeQuery = RangeQuery.of(r -> r
                        .field("maxAge")
                        .gte(JsonData.of(request.getMinAge()))
                );
                boolQueryBuilder.filter(maxAgeQuery._toQuery());
            }
            if (request.getMaxAge() != null) {
                RangeQuery minAgeQuery = RangeQuery.of(r -> r
                        .field("minAge")
                        .lte(JsonData.of(request.getMaxAge()))
                );
                boolQueryBuilder.filter(minAgeQuery._toQuery());
            }
        }

        // Price range filter
        if (request.hasPriceFilter()) {
            RangeQuery.Builder priceQueryBuilder = new RangeQuery.Builder().field("price");
            if (request.getMinPrice() != null) {
                priceQueryBuilder.gte(JsonData.of(request.getMinPrice()));
            }
            if (request.getMaxPrice() != null) {
                priceQueryBuilder.lte(JsonData.of(request.getMaxPrice()));
            }
            boolQueryBuilder.filter(priceQueryBuilder.build()._toQuery());
        }

        // Date filter
        if (request.hasDateFilter()) {
            RangeQuery dateQuery = RangeQuery.of(r -> r
                    .field("nextSessionDate")
                    .gte(JsonData.of(request.getStartDate().toString()))
            );
            boolQueryBuilder.filter(dateQuery._toQuery());
        }

        // Build final query
        Query finalQuery = boolQueryBuilder.build()._toQuery();


        // Pagination and sorting
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), buildSort(request.getSort()));
        NativeQuery searchQuery = queryBuilder.withQuery(finalQuery).withPageable(pageable).build();

        // Execute search
        SearchHits<CourseDocument> searchHits = elasticsearchOperations.search(searchQuery, CourseDocument.class);

        // Extract results
        List<CourseDocument> courses = searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());

        return new SearchResponse(searchHits.getTotalHits(), courses, request.getPage(), request.getSize());
    }

    public List<String> suggestTitles(String prefix) {
        log.debug("Getting autocomplete suggestions for prefix: {}", prefix);
        
        try {
            // Simple prefix query on title field
            NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q
                    .wildcard(w -> w
                        .field("title")
                        .value(prefix + "*")
                    )
                )
                .withPageable(PageRequest.of(0, 10))
                .build();

            SearchHits<CourseDocument> searchHits = elasticsearchOperations.search(query, CourseDocument.class);
            
            return searchHits.getSearchHits().stream()
                .map(hit -> hit.getContent().getTitle())
                .distinct()
                .collect(Collectors.toList());
            
        } catch (Exception e) {
            log.error("Failed to get autocomplete suggestions: {}", e.getMessage(), e);
            return List.of();
        }
    }

    private Sort buildSort(String sortType) {
        return switch (sortType) {
            case "priceAsc" -> Sort.by(Sort.Direction.ASC, "price");
            case "priceDesc" -> Sort.by(Sort.Direction.DESC, "price");
            default -> Sort.by(Sort.Direction.ASC, "nextSessionDate");
        };
    }

    public void saveAllCourses(List<CourseDocument> courses) {
        courseRepository.saveAll(courses);
    }

    public long countCourses() {
        return courseRepository.count();
    }

    public void deleteAllCourses() {
        courseRepository.deleteAll();
    }
}