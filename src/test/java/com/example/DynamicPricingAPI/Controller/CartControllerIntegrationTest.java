package com.example.DynamicPricingAPI.Controller;

import com.example.DynamicPricingAPI.Repository.CartItemRepository;
import com.example.DynamicPricingAPI.Repository.CartRepository;
import com.example.DynamicPricingAPI.Repository.CategoryRepository;
import com.example.DynamicPricingAPI.Repository.ProductRepository;
import com.example.DynamicPricingAPI.Repository.UserRepository;
import com.example.DynamicPricingAPI.model.Cart;
import com.example.DynamicPricingAPI.model.Category;
import com.example.DynamicPricingAPI.model.Product;
import com.example.DynamicPricingAPI.model.User;
import com.example.DynamicPricingAPI.security.JwtUtil;
import org.h2.jdbc.JdbcSQLIntegrityConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CartControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        cartItemRepository.deleteAll();
        cartRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createsCartForJwtUserWithoutAcceptingClientSuppliedCartFields() throws Exception {
        User demoUser = new User();
        demoUser.setEmail("demo@eghosa.dev");
        demoUser.setPassword(passwordEncoder.encode("Demo123!"));
        demoUser.setName("Demo Shopper");
        demoUser.setRole(User.Role.USER);
        userRepository.save(demoUser);

        String token = jwtUtil.generateToken(demoUser.getEmail(), demoUser.getRole().name());
        mockMvc.perform(post("/cart")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.userEmail").value("demo@eghosa.dev"));
    }

    @Test
    void unsavedPlaceholderUserCausesTheOriginalHibernateException() {
        User placeholderUser = new User();
        placeholderUser.setId(0L);

        Cart cart = new Cart();
        cart.setStatus("ACTIVE");
        cart.setUser(placeholderUser);

        assertThatThrownBy(() -> cartRepository.saveAndFlush(cart))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasRootCauseInstanceOf(JdbcSQLIntegrityConstraintViolationException.class);
    }

    @Test
    void addCartItemReturnsTheSeededProductDetailsUsedBySwagger() throws Exception {
        User demoUser = new User();
        demoUser.setEmail("demo@eghosa.dev");
        demoUser.setPassword(passwordEncoder.encode("Demo123!"));
        demoUser.setName("Demo Shopper");
        demoUser.setRole(User.Role.USER);
        userRepository.save(demoUser);

        Category category = categoryRepository.save(new Category("Electronics", "Demo products"));
        Product product = productRepository.save(new Product(null, "Wireless Noise-Cancelling Headphones", "Demo product", 129.99, 18, category, null));
        Cart cart = cartRepository.save(new Cart(demoUser, "ACTIVE"));
        String token = jwtUtil.generateToken(demoUser.getEmail(), demoUser.getRole().name());

        mockMvc.perform(post("/cart/{cartId}/item", cart.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + product.getId() + ",\"quantity\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(product.getId()))
                .andExpect(jsonPath("$.productName").value("Wireless Noise-Cancelling Headphones"))
                .andExpect(jsonPath("$.quantity").value(1));
    }
}
