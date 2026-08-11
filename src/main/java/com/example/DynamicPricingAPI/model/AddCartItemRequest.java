package com.example.DynamicPricingAPI.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Product and quantity to add to the authenticated user's cart")
public class AddCartItemRequest {
    @Schema(description = "Seeded demo product ID. 1 is Wireless Noise-Cancelling Headphones.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;

    @Schema(description = "Number of units to add", example = "1", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int quantity;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
