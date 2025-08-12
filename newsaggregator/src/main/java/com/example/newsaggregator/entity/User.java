package com.example.newsaggregator.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "users")
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long userId;

  private String name;

  private String email;

  private String password;

  private boolean isEnabled;

  private String role;

  @OneToMany(mappedBy = "user",cascade = CascadeType.ALL)
  private List<Preference> preferences;

  @OneToMany(mappedBy = "user",cascade = {CascadeType.PERSIST,CascadeType.MERGE})
  private List<News> news;

  public User() {
    // Default constructor for JPA
  }

  // Private constructor that takes Builder
  private User(Builder builder) {
    this.userId = builder.userId;
    this.name = builder.name;
    this.email = builder.email;
    this.password = builder.password;
    this.isEnabled = builder.isEnabled;
    this.role = builder.role;
    this.news=builder.news;
    this.preferences=builder.preferences;
  }

  // Getters
  public Long getUserId() {
    return userId;
  }

  public List<Preference> getPreferences() {
    return preferences;
  }

  public void setPreferences(List<Preference> preferences) {
    this.preferences = preferences;
  }

  public List<News> getNews() {
    return news;
  }

  public void setNews(List<News> news) {
    this.news = news;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public void setEnabled(boolean enabled) {
    isEnabled = enabled;
  }

  public void setRole(String role) {
    this.role = role;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }

  public String getPassword() {
    return password;
  }

  public boolean isEnabled() {
    return isEnabled;
  }

  public String getRole() {
    return role;
  }

  // Builder entry method
  public static Builder builder() {
    return new Builder();
  }

  // ===== Builder class =====
  public static final class Builder {
    private Long userId;
    private String name;
    private String email;
    private String password;
    private boolean isEnabled;
    private String role;
    private List<News> news;
    private List<Preference> preferences;
    private Builder() {
    }

    public Builder userId(Long userId) {
      this.userId = userId;
      return this;
    }

    public Builder name(String name) {
      this.name = name;
      return this;
    }

    public Builder email(String email) {
      this.email = email;
      return this;
    }

    public Builder password(String password) {
      this.password = password;
      return this;
    }

    public Builder isEnabled(boolean isEnabled) {
      this.isEnabled = isEnabled;
      return this;
    }

    public Builder role(String role) {
      this.role = role;
      return this;
    }

    public Builder news(List<News> news) {
      this.news = news;
      return this;
    }

    public Builder preferences(List<Preference> preferences) {
      this.preferences = preferences;
      return this;
    }

    public User build() {
      return new User(this); // ✅ pass builder to constructor
    }
  }
}
