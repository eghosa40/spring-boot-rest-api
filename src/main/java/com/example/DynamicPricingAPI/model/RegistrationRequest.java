package com.example.DynamicPricingAPI.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Details for a standard USER account")
public class RegistrationRequest {
    private String email;
    @Schema(format = "password")
    private String password;
    private String name;
    private String phoneNumber;
    private String address;

    public User toUser() {
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);
        user.setName(name);
        user.setPhoneNumber(phoneNumber);
        user.setAddress(address);
        return user;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
