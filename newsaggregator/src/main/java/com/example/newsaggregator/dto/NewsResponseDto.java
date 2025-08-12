package com.example.newsaggregator.dto;

import java.time.LocalDateTime;
import java.util.List;

public class NewsResponseDto {
    private String status;
    private int totalResults;
    private List<ArticleDto> articles;

    // Getters & Setters
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTotalResults() {
        return totalResults;
    }

    public void setTotalResults(int totalResults) {
        this.totalResults = totalResults;
    }

    public List<ArticleDto> getArticles() {
        return articles;
    }

    public void setArticles(List<ArticleDto> articles) {
        this.articles = articles;
    }
}
