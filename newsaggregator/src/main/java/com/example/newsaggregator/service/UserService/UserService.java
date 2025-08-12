package com.example.newsaggregator.service.UserService;


import com.example.newsaggregator.dto.LoginDto;
import com.example.newsaggregator.dto.UserModel;
import com.example.newsaggregator.entity.News;
import com.example.newsaggregator.entity.Preference;
import com.example.newsaggregator.entity.User;
import com.example.newsaggregator.exception.TokenExpiredException;
import com.example.newsaggregator.exception.UserNotFoundException;

import java.util.List;

public interface UserService {
  User registerUser(UserModel userModel);

  User autheticateUser(LoginDto loginDto);

  void createVerificationToken(User user, String token);

  boolean validateTokenAndEnableUser(String token) throws TokenExpiredException;

  String createNewVerificationTokenAndInvalidateOldToken(String oldToken);

  List<Preference> fetchPreferences(long userId);

 List<Preference> updatePreferences(long userId,List<Preference> preferences);


 String updateNewsArticleToRead(long userId,long articleId) throws UserNotFoundException;


  String updateNewsArticleToFavourite(long userId,long articleId) throws UserNotFoundException;


  List<News> fetchReadNewsArticles(long userId) throws UserNotFoundException;

  List<News> fetchFavouriteNewsArticles(long userId) throws UserNotFoundException;


}
