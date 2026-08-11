package com.example.DynamicPricingAPI.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A product line in a cart")
public class CartItemResponse {
    private Long id;
    private Long cartId;
    private Long productId;
    private String productName;
    private int quantity;
    private double calculatedPrice;

    public static CartItemResponse from(CartItem cartItem) {
        CartItemResponse response = new CartItemResponse();
        response.id = cartItem.getId();
        response.cartId = cartItem.getCart().getId();
        response.productId = cartItem.getProduct().getId();
        response.productName = cartItem.getProduct().getName();
        response.quantity = cartItem.getQuantity();
        response.calculatedPrice = cartItem.getCalculatedPrice();
        return response;
    }

    public Long getId() { return id; }
    public Long getCartId() { return cartId; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getCalculatedPrice() { return calculatedPrice; }
}
