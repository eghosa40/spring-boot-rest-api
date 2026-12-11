package com.example.DynamicPricingAPI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Authentication is handled by JWTs, so Spring's default in-memory user is not needed
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class DynamicPricingApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(DynamicPricingApiApplication.class, args);
	}
}
