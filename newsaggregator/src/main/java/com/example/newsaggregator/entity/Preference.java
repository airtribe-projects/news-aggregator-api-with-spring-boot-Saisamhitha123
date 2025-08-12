package com.example.newsaggregator.entity;

import jakarta.persistence.*;

@Entity
public class Preference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long prefId;
    private String name;
@ManyToOne
private User user;
}
