package com.example.newsaggregator.service.NewsFetchingService.impl;

import com.example.newsaggregator.dto.ArticleDto;
import com.example.newsaggregator.dto.NewsResponseDto;
import com.example.newsaggregator.entity.PagedResponse;
import com.example.newsaggregator.service.NewsFetchingService.NewsFetchingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

@Service
public class NewsFetchingServiceImplementation implements NewsFetchingService {


    @Autowired
    WebClient _webClient;
    private String BASE_URL = "https://newsapi.org/v2/everything";


    @Override
    public Mono<PagedResponse<ArticleDto>> fetchNews(
            String preference,
            int pageNumber,
            String sortBy,
            int pageSize,
            Sort.Direction sortDir
    ) {
        Pageable pageable = PageRequest.of(
                pageNumber,
                pageSize,
                sortDir.isAscending() ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending()
        );

        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromHttpUrl(BASE_URL)
                .queryParam("q", preference)
                .queryParam("page", pageable.getPageNumber() + 1)
                .queryParam("pageSize", pageable.getPageSize())
                .queryParam("sortBy", sortBy)
                .queryParam("sortDir", sortDir);


        return _webClient.get()
                .uri(uriComponentsBuilder.toUriString())
                .header("X-Api-Key", "7a85394db3c94178890aab31da2272d8")
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,
                        clientResponse -> Mono.error(new RuntimeException("4xx error")))
                .bodyToMono(NewsResponseDto.class)
                .map(newsResponse -> {
                    List<ArticleDto> articles = newsResponse.getArticles();
                    int page = pageNumber;
                    int size = pageSize;
                    long totalElements = newsResponse.getTotalResults();
                    int totalPages = (int) Math.ceil((double) totalElements / size);
                    boolean first = page == 0;
                    boolean last = page >= totalPages - 1;

                    return new PagedResponse<>(
                            articles,
                            page,
                            size,
                            totalElements,
                            totalPages,
                            first,
                            last
                    );
                });
    }




}
