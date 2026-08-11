package com.example.DynamicPricingAPI.Controller;
import com.example.DynamicPricingAPI.model.Category;
import com.example.DynamicPricingAPI.Service.CategoryService;
import com.example.DynamicPricingAPI.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/categories")
@Tag(name = "Categories", description = "Product categories")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @Operation(summary = "Create a category")
    public ResponseEntity<Category> createCategory(@Valid @RequestBody Category category) {
        Category createdCategory = categoryService.createCategory(category.getName(), category.getDescription());
        return ResponseEntity.ok(createdCategory);
    }

    @GetMapping
    @Operation(summary = "List all categories")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @GetMapping("/{name}")
    @Operation(summary = "Get a category by name")
    public ResponseEntity<Category> getCategoryByName(@PathVariable String name) {
        return categoryService.findByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
