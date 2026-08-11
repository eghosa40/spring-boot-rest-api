package com.example.DynamicPricingAPI.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Permitted cart update fields")
public class UpdateCartRequest {
    @Schema(example = "ACTIVE")
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
