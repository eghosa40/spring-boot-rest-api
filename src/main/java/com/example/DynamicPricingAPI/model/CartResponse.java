package com.example.DynamicPricingAPI.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Cart details returned to the authenticated user")
public class CartResponse {
    private Long id;
    private String status;
    private String userEmail;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

    public static CartResponse from(Cart cart) {
        CartResponse response = new CartResponse();
        response.id = cart.getId();
        response.status = cart.getStatus();
        response.userEmail = cart.getUser() == null ? null : cart.getUser().getEmail();
        response.createdDate = cart.getCreatedDate();
        response.updatedDate = cart.getUpdatedDate();
        return response;
    }

    public Long getId() { return id; }
    public String getStatus() { return status; }
    public String getUserEmail() { return userEmail; }
    public LocalDateTime getCreatedDate() { return createdDate; }
    public LocalDateTime getUpdatedDate() { return updatedDate; }
}
