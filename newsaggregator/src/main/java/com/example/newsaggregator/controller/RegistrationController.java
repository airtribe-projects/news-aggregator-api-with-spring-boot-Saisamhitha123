package com.example.newsaggregator.controller;

import com.example.newsaggregator.dto.LoginDto;
import com.example.newsaggregator.dto.LoginResponse;
import com.example.newsaggregator.dto.UserModel;
import com.example.newsaggregator.entity.User;
import com.example.newsaggregator.exception.TokenExpiredException;
import com.example.newsaggregator.service.JWTService.JwtService;
import com.example.newsaggregator.service.UserService.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class RegistrationController {

    @Autowired
    private UserService _userService;

    @Autowired
    JwtService _jwtService;

    @PostMapping("/register")
    public User register(@RequestBody UserModel user, HttpServletRequest request) {
        User userEntity =  _userService.registerUser(user);
        String token = UUID.randomUUID().toString();
        String applicationUrl = getApplicationUrl(request) + "/verifyRegistration?token=" + token;
        _userService.createVerificationToken(userEntity, token);
        System.out.println("Verification token created for user: " + userEntity.getEmail());
        System.out.println("Verification url: " + applicationUrl);
        return userEntity;
    }

    @PostMapping("/verifyRegistration")
    public String verifyRegistration(@RequestParam String token) throws TokenExpiredException {
        boolean isValid = _userService.validateTokenAndEnableUser(token);
        if (!isValid) {
            return "Invalid token";
        }
        return "User enabled successfully";
    }


    private String getApplicationUrl(HttpServletRequest request) {
        return request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath();
    }

    @PostMapping("/signIn")
    public ResponseEntity<LoginResponse> authenticate(@RequestBody LoginDto loginUserDto) {
        System.out.println("ch");
        User authenticatedUser = _userService.autheticateUser(loginUserDto);
        System.out.println(authenticatedUser+"hhh");
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(authenticatedUser.getEmail())
                .password(authenticatedUser.getPassword()) // hashed
                .authorities(authenticatedUser.getRole())
                .build();
        System.out.println(userDetails+"ll");
        String jwtToken = _jwtService.generateToken(userDetails);

        LoginResponse loginResponse = new LoginResponse(jwtToken, _jwtService.getExpirationTime());

        return ResponseEntity.ok(loginResponse);
    }

}
