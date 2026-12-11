package com.example.DynamicPricingAPI.security;

import com.example.DynamicPricingAPI.Repository.UserRepository;
import com.example.DynamicPricingAPI.model.User;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end checks of the security rules against the real filter chain,
 * using the in-memory H2 database from src/test/resources.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    private static final String PRODUCT_JSON =
            "{\"name\":\"Goggles\",\"description\":\"Test\",\"basePrice\":49.99,\"stock\":5}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Test
    void anyoneCanBrowseProducts() throws Exception {
        mockMvc.perform(get("/products")).andExpect(status().isOk());
    }

    @Test
    void creatingAProductWithoutATokenReturns401() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(PRODUCT_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void normalUserCannotCreateAProduct() throws Exception {
        String token = registerAndLogin();

        mockMvc.perform(post("/products")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(PRODUCT_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateAProduct() throws Exception {
        String token = login("admin@test.local", "admin-password");

        mockMvc.perform(post("/products")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(PRODUCT_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void invalidTokenIsTreatedAsUnauthenticated() throws Exception {
        mockMvc.perform(get("/cart/1").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void onlyAdminCanListUsers() throws Exception {
        String userToken = registerAndLogin();
        String adminToken = login("admin@test.local", "admin-password");

        mockMvc.perform(get("/user").header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/user").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void registeringCannotGrantAdminAndNeverReturnsThePassword() throws Exception {
        String email = uniqueEmail();
        String body = "{\"name\":\"Mallory\",\"email\":\"" + email + "\",\"password\":\"secret123\",\"role\":\"ADMIN\"}";

        mockMvc.perform(post("/user/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.role").value("USER"));

        assertEquals(User.Role.USER, userRepository.findByEmail(email).orElseThrow().getRole());
    }

    private String registerAndLogin() throws Exception {
        String email = uniqueEmail();
        String body = "{\"name\":\"Test User\",\"email\":\"" + email + "\",\"password\":\"secret123\"}";
        mockMvc.perform(post("/user/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        return login(email, "secret123");
    }

    private String login(String email, String password) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        MvcResult result = mockMvc.perform(post("/user/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@test.local";
    }
}
