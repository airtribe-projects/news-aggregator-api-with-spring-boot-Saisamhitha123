package com.example.newsaggregator.entity;

import com.example.newsaggregator.dto.ArticleDto;
import jakarta.persistence.*;

import java.util.List;
@Entity
public class News {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long newsId;

    private String status;
    private int totalResults;

    @OneToMany(mappedBy = "news",cascade = CascadeType.ALL)
    private List<Article> articles;


    @ManyToOne
    private User user;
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

    public List<Article> getArticles() {
        return articles;
    }

    public void setArticles(List<Article> articles) {
        this.articles = articles;
    }
}
