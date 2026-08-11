package com.example.DynamicPricingAPI.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User details returned by the API; password hashes are never exposed")
public class UserResponse {
    private Long id;
    private String email;
    private String name;
    private String phoneNumber;
    private String address;
    private User.Role role;

    public static UserResponse from(User user) {
        UserResponse response = new UserResponse();
        response.id = user.getId();
        response.email = user.getEmail();
        response.name = user.getName();
        response.phoneNumber = user.getPhoneNumber();
        response.address = user.getAddress();
        response.role = user.getRole();
        return response;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getAddress() { return address; }
    public User.Role getRole() { return role; }
}
