package com.example.DynamicPricingAPI.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Status")
public class HomeController {
    @GetMapping("/")
    @Operation(summary = "Confirm the API is running")
    public String home(){
        return "Dynamic Pricing API is working!";
    }
}
