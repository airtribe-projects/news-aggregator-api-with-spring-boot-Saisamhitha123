package com.example.newsaggregator.controller;

import com.example.newsaggregator.dto.ArticleDto;
import com.example.newsaggregator.dto.NewsResponseDto;
import com.example.newsaggregator.entity.News;
import com.example.newsaggregator.entity.PagedResponse;
import com.example.newsaggregator.entity.Preference;
import com.example.newsaggregator.exception.UserNotFoundException;
import com.example.newsaggregator.service.NewsFetchingService.NewsFetchingService;
import com.example.newsaggregator.service.UserService.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.nio.file.AccessDeniedException;
import java.util.List;

@RestController

public class NewsController {

    @Autowired
    NewsFetchingService newsFetchingService;

    @Autowired
    UserService userService;
    @GetMapping("/api/news")
    public Mono<PagedResponse<ArticleDto>> fetchNews(@RequestParam String preferences,
                                            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
                                            @RequestParam(value = "sortBy", defaultValue = "cohortId") String sortBy,
                                            @RequestParam(value = "pageNumber", defaultValue = "0") int pageNumber,
                                            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isUser = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("USER"));

        if (!isUser) {
            return Mono.error(new AccessDeniedException("Not authorized"));
        }

        Sort.Direction direction = sortDir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        return newsFetchingService.fetchNews(preferences, pageNumber, sortBy, pageSize, direction);
    }


    @GetMapping("/api/{userId}/preferences")
    public ResponseEntity<List<Preference>> fetchPreferences(@PathVariable long userId) {
        List<Preference> preferenceList = userService.fetchPreferences(userId);
        return new ResponseEntity<>(preferenceList, HttpStatus.OK);
    }


    @PutMapping("/api/{userId}/preferences")
    public ResponseEntity<List<Preference>> fetchPreferences(@PathVariable long userId, @RequestBody List<Preference> preferences) {
        List<Preference> preferenceList = userService.updatePreferences(userId, preferences);
        return new ResponseEntity<>(preferenceList, HttpStatus.OK);
    }


    @PostMapping("/api/{userId}/news/{articleId}/read")
    public ResponseEntity<String> updateNewsArticleToRead(@PathVariable long userId, @PathVariable long articleId) throws UserNotFoundException {
        String string = userService.updateNewsArticleToRead(userId, articleId);
        return new ResponseEntity<>(string, HttpStatus.OK);
    }


    @PostMapping("/api/{userId}/news/{articleId}/favourite")
    public ResponseEntity<String> updateNewsArticleToFavourite(@PathVariable long userId, @PathVariable long articleId) throws UserNotFoundException {
        String string = userService.updateNewsArticleToFavourite(userId, articleId);
        return new ResponseEntity<>(string, HttpStatus.OK);
    }

    @GetMapping("/api/{userId}/news/read")
    public ResponseEntity<List<News>> fetchReadNewsArticles(@PathVariable long userId) throws UserNotFoundException {
        List<News> news = userService.fetchReadNewsArticles(userId);
        return new ResponseEntity<>(news, HttpStatus.OK);
    }


    @GetMapping("/api/{userId}/news/favourite")
    public ResponseEntity<List<News>> fetchFavouriteNewsArticles(@PathVariable long userId) throws UserNotFoundException {
        List<News> news = userService.fetchFavouriteNewsArticles(userId);
        return new ResponseEntity<>(news, HttpStatus.OK);
    }
}
