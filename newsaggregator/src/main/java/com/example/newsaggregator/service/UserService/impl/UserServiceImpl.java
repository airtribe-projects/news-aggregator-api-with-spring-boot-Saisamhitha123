package com.example.newsaggregator.service.UserService.impl;

import java.util.*;
import java.util.stream.Collectors;

import com.example.newsaggregator.dto.LoginDto;
import com.example.newsaggregator.dto.UserModel;
import com.example.newsaggregator.entity.*;
import com.example.newsaggregator.exception.UserNotFoundException;
import com.example.newsaggregator.repository.UserRepository;
import com.example.newsaggregator.repository.VerificationTokenRepository;
import com.example.newsaggregator.service.UserService.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class UserServiceImpl implements UserService {

  @Autowired
  private UserRepository _userRepository;

  @Autowired
  private VerificationTokenRepository _verificationTokenRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Autowired
  private AuthenticationManager authenticationManager;

  @Override
  public User registerUser(UserModel userModel) {
    User user = User.builder()
            .password(passwordEncoder.encode(userModel.getPassword()))
            .email(userModel.getEmail()).role("USER").name(userModel.getFirstName())
            .isEnabled(false).build();
    _userRepository.save(user);
    return user;
  }

  @Override
  public User autheticateUser(LoginDto loginDto) {

    authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                    loginDto.getEmail(),
                    loginDto.getPassword()
            )

    );

    return _userRepository.findByEmail(loginDto.getEmail())
            .orElseThrow();
  }

  @Override
  public void createVerificationToken(User user, String token) {
    _verificationTokenRepository.save(new VerificationToken(token, user));
  }

  @Override
  public boolean validateTokenAndEnableUser(String token) {
    VerificationToken verificationToken = _verificationTokenRepository.findByToken(token);
    if (verificationToken == null) {
      return false;
    }
    if (verificationToken.getExpirationDate().getTime() > System.currentTimeMillis()) {
      User user = verificationToken.getUser();
      if (!user.isEnabled()) {
        user.setEnabled(true);
        _userRepository.save(user);
        _verificationTokenRepository.delete(verificationToken);
        return true;
      } else {
        return false;
      }
    } else {
      return false;
    }
  }

  @Override
  public String createNewVerificationTokenAndInvalidateOldToken(String oldToken) {
    VerificationToken oldVerificationToken = _verificationTokenRepository.findByToken(oldToken);
    if (oldVerificationToken == null) {
      return "Invalid token";
    }
    oldVerificationToken.setToken(UUID.randomUUID().toString());
    oldVerificationToken.setExpirationDate(VerificationToken.calculateExpirationTime());
    _verificationTokenRepository.save(oldVerificationToken);
    return "New token generated successfully";
  }

  public List<Preference> fetchPreferences(long userId) {
    return _userRepository.findById(userId)
            .map(User::getPreferences)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
  }

  public List<Preference> updatePreferences(long userId, List<Preference> preferences) {
    User user = _userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

    user.getPreferences().addAll(preferences);
    _userRepository.save(user);

    return user.getPreferences();
  }

  public String updateNewsArticleToRead(long userId, long articleId) throws UserNotFoundException {
    User user = _userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));


    Optional<Article> articleOpt = user.getNews().stream()
            .flatMap(news -> news.getArticles().stream())
            .filter(article -> article.getArticleId() == articleId)
            .findFirst();

    Optional<AbstractMap.SimpleEntry<News, Article>> result = user.getNews().stream()
            .flatMap(news -> news.getArticles().stream()
                    .filter(article -> article.getArticleId() == articleId)
                    .map(article -> new AbstractMap.SimpleEntry<>(news, article)))
            .findFirst();

    if (result.isEmpty()) {
      return "Article is not found";
    }
    AbstractMap.SimpleEntry<News, Article> entry = result.get();

    News news = entry.getKey();       // The news object
    Article article = entry.getValue();


    article.setRead(true);
    List<News> newsList = user.getNews(); // Get the current list
    newsList.add(news);                   // Add the new News object
    user.setNews(newsList);

    _userRepository.save(user);

    return "Article marked as read successfully";

  }

  public String updateNewsArticleToFavourite(long userId, long articleId) throws UserNotFoundException {
    User user = _userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));


    Optional<Article> articleOpt = user.getNews().stream()
            .flatMap(news -> news.getArticles().stream())
            .filter(article -> article.getArticleId() == articleId)
            .findFirst();

    Optional<AbstractMap.SimpleEntry<News, Article>> result = user.getNews().stream()
            .flatMap(news -> news.getArticles().stream()
                    .filter(article -> article.getArticleId() == articleId)
                    .map(article -> new AbstractMap.SimpleEntry<>(news, article)))
            .findFirst();

    if (result.isEmpty()) {
      return "Article is not found";
    }
    AbstractMap.SimpleEntry<News, Article> entry = result.get();

    News news = entry.getKey();       // The news object
    Article article = entry.getValue();


    article.setFavourite(true);
    List<News> newsList = user.getNews(); // Get the current list
    newsList.add(news);                   // Add the new News object
    user.setNews(newsList);

    _userRepository.save(user);

    return "Article marked as read successfully";

  }

  public List<News> fetchReadNewsArticles(long userId) throws UserNotFoundException {

    User user = _userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

    Map<News, List<Article>> newsWithReadArticles =
            user.getNews().stream()
                    .filter(news -> news.getArticles().stream().anyMatch(Article::isRead))
                    .collect(Collectors.toMap(
                            news -> news,
                            news -> news.getArticles().stream()
                                    .filter(Article::isRead)
                                    .toList()
                    ));

    News news = null;
    for (Map.Entry<News, List<Article>> entry : newsWithReadArticles.entrySet()) {
      news = entry.getKey();
      List<Article> readArticles = entry.getValue();
      news.setArticles(readArticles);

    }

    return new ArrayList<>(List.of(news));

  }


  public List<News> fetchFavouriteNewsArticles(long userId) throws UserNotFoundException {

    User user = _userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

    Map<News, List<Article>> newsWithReadArticles =
            user.getNews().stream()
                    .filter(news -> news.getArticles().stream().anyMatch(Article::isRead))
                    .collect(Collectors.toMap(
                            news -> news,
                            news -> news.getArticles().stream()
                                    .filter(Article::isFavourite)
                                    .toList()
                    ));

    News news = null;
    for (Map.Entry<News, List<Article>> entry : newsWithReadArticles.entrySet()) {
      news = entry.getKey();
      List<Article> readArticles = entry.getValue();
      news.setArticles(readArticles);

    }

    return new ArrayList<>(List.of(news));

  }
}
