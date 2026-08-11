package com.example.DynamicPricingAPI.Controller;

import com.example.DynamicPricingAPI.Service.CartService;
import com.example.DynamicPricingAPI.Service.UserService;
import com.example.DynamicPricingAPI.config.OpenApiConfig;
import com.example.DynamicPricingAPI.model.AddCartItemRequest;
import com.example.DynamicPricingAPI.model.Cart;
import com.example.DynamicPricingAPI.model.CartItem;
import com.example.DynamicPricingAPI.model.CartItemResponse;
import com.example.DynamicPricingAPI.model.CartResponse;
import com.example.DynamicPricingAPI.model.Product;
import com.example.DynamicPricingAPI.model.UpdateCartRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/cart")
@Tag(name = "Cart", description = "Cart and cart-item operations")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class CartController {
    private final CartService cartService;
    private final UserService userService;

    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    @PostMapping
    @Operation(summary = "Create a cart", description = "Creates an ACTIVE cart for the authenticated JWT user. No request body is required.")
    @ApiResponse(responseCode = "200", description = "Active cart created for the authenticated user",
            content = @Content(examples = @ExampleObject(value = "{\"id\":1,\"status\":\"ACTIVE\",\"userEmail\":\"demo@eghosa.dev\"}")))
    public ResponseEntity<CartResponse> createCart(Authentication authentication) {
        Cart cart = new Cart();
        cart.setUser(userService.getUserByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Authenticated user was not found")));
        return ResponseEntity.ok(CartResponse.from(cartService.createCart(cart)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a cart by ID")
    public ResponseEntity<CartResponse> getCartById(@PathVariable Long id) {
        return ResponseEntity.ok(CartResponse.from(cartService.getCartId(id)));
    }

    @GetMapping("/{id}/items")
    @Operation(summary = "List a cart's items")
    public ResponseEntity<List<CartItemResponse>> getCartItems(@PathVariable Long id) {
        return ResponseEntity.ok(cartService.getAllCartItems(id).stream().map(CartItemResponse::from).toList());
    }

    @PostMapping("/{cartId}/item")
    @Operation(summary = "Add a product to your cart", description = "Use the cart ID returned by POST /cart. Product ID 1 is a seeded demo product: Wireless Noise-Cancelling Headphones.")
    @ApiResponse(responseCode = "200", description = "Product added to the cart",
            content = @Content(examples = @ExampleObject(value = "{\"id\":1,\"cartId\":1,\"productId\":1,\"productName\":\"Wireless Noise-Cancelling Headphones\",\"quantity\":1,\"calculatedPrice\":129.99}")))
    public ResponseEntity<CartItemResponse> addCartItem(
            @Parameter(description = "Cart ID returned by POST /cart", example = "1") @PathVariable Long cartId,
            @RequestBody AddCartItemRequest request) {
        CartItem cartItem = new CartItem();
        Product product = new Product();
        product.setId(request.getProductId());
        cartItem.setProduct(product);
        cartItem.setQuantity(request.getQuantity());
        return ResponseEntity.ok(CartItemResponse.from(cartService.addCartItem(cartId, cartItem)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a cart")
    public ResponseEntity<CartResponse> updateCart(@PathVariable Long id, @RequestBody UpdateCartRequest request) {
        Cart cart = new Cart();
        cart.setStatus(request.getStatus());
        return ResponseEntity.ok(CartResponse.from(cartService.updateCart(id, cart)));
    }

    @DeleteMapping("/{cartId}/item/{itemId}")
    @Operation(summary = "Remove an item from a cart")
    public ResponseEntity<Void> removeCartItem(@PathVariable Long cartId, @PathVariable Long itemId) {
        cartService.removeCartItem(cartId, itemId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/total")
    @Operation(summary = "Calculate your cart total", description = "Use the cart ID returned by POST /cart after adding a product.")
    public ResponseEntity<Double> calculateCartTotal(@Parameter(description = "Cart ID returned by POST /cart", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(cartService.calculateCartTotal(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a cart")
    public ResponseEntity<Void> deleteCart(@PathVariable Long id) {
        cartService.deleteCart(id);
        return ResponseEntity.noContent().build();
    }
}
