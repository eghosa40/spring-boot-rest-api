package com.example.DynamicPricingAPI.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Email and password used to obtain a JWT")
public class LoginRequest {
    @Schema(example = "demo@eghosa.dev")
    private String email;

    @Schema(example = "Demo123!", format = "password")
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
