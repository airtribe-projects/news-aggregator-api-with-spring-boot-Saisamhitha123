package com.example.newsaggregator.entity;

import jakarta.persistence.*;

@Entity
public class Source {
    @Id

    private String id;
    private String name;

    @OneToOne
    private Article article;
    // Getters & Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
