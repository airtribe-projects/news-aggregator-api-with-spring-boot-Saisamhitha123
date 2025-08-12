package com.example.newsaggregator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class NewsaggregatorApplication {

	public static void main(String[] args) {

		SpringApplication.run(NewsaggregatorApplication.class, args);


	}

}
