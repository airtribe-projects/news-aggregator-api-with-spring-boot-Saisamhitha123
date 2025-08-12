##News Aggregator API

A Spring Boot REST API that fetches and serves news articles based on user preferences with JWT-based authentication and pagination.

##Features

User registration, login with JWT authentication
Fetch news articles from an external API based on preferences
Pagination, sorting, and filtering support for news fetching
H2 in-memory database for user and preference management
Token verification for user registration

##Technologies Used

Java 17+
Spring Boot 3.x
Spring Security with JWT
Spring WebFlux (Reactive WebClient)
Spring Data JPA with H2 database
Gradle build system

##Prerequisites

Java 17 
Gradle installed

##Running the Application

git clone

##API Endpoints

POST /register
POST /verifyRegistration?token=YOUR_VERIFICATION_TOKEN
POST /signIn
GET /api/news
GET /api/{userId}/preferences
PUT /api/{userId}/preferences
POST /api/{userId}/news/{articleId}/read
POST /api/{userId}/news/{articleId}/favourite
GET /api/{userId}/news/read
GET /api/{userId}/news/favourite

