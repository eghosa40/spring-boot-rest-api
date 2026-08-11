package com.example.DynamicPricingAPI.Controller;

import com.example.DynamicPricingAPI.Service.UserService;
import com.example.DynamicPricingAPI.config.OpenApiConfig;
import com.example.DynamicPricingAPI.model.LoginRequest;
import com.example.DynamicPricingAPI.model.RegistrationRequest;
import com.example.DynamicPricingAPI.model.User;
import com.example.DynamicPricingAPI.model.UserResponse;
import com.example.DynamicPricingAPI.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
@Tag(name = "Users", description = "Registration and ADMIN-only user management")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a standard USER account")
    public ResponseEntity<UserResponse> registerUser(@RequestBody RegistrationRequest request) {
        return ResponseEntity.ok(UserResponse.from(userService.registerUser(request.toUser())));
    }

    @PostMapping("/login")
    @Operation(tags = "Authentication", summary = "Log in to the portfolio demo", description = "The pre-filled demo credentials return a USER JWT. Copy the token into Swagger UI's Authorize dialog; Swagger adds the Bearer prefix automatically.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @io.swagger.v3.oas.annotations.media.Content(examples = @io.swagger.v3.oas.annotations.media.ExampleObject(value = "{\"email\":\"demo@eghosa.dev\",\"password\":\"Demo123!\"}"))))
    @ApiResponse(responseCode = "200", description = "JWT generated successfully")
    public ResponseEntity<Map<String, String>> loginUser(@RequestBody LoginRequest request) {
        String token = userService.loginUser(request.getEmail(), request.getPassword());
        Map<String, String> responseBody = new HashMap<>();
        responseBody.put("token", token);
        return ResponseEntity.ok().header(HttpHeaders.AUTHORIZATION, "Bearer " + token).body(responseBody);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "List users (ADMIN only)")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers().stream().map(UserResponse::from).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Get a user by ID (ADMIN only)")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
    public ResponseEntity<Optional<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id).map(UserResponse::from));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Delete a user (ADMIN only)")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}

