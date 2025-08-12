package com.example.newsaggregator.service.NewsFetchingService;

import com.example.newsaggregator.dto.ArticleDto;
import com.example.newsaggregator.dto.NewsResponseDto;
import com.example.newsaggregator.entity.PagedResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public interface NewsFetchingService {

    public Mono<PagedResponse<ArticleDto>> fetchNews(
            String preference,
            int pageNumber,
            String sortBy,
            int pageSize,
            Sort.Direction sortDir
    );
}
