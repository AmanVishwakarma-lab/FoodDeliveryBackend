package com.example.FoodDeliveryBackend.controller;

import com.example.FoodDeliveryBackend.dto.CategoryRequest;
import com.example.FoodDeliveryBackend.dto.CategoryResponse;
import com.example.FoodDeliveryBackend.service.CategoryService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@Tag(
        name = "Categories",
        description = "Restaurant food category APIs"
)
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CategoryRequest request,
            Authentication authentication) {

        CategoryResponse response =
                categoryService.createCategory(
                        request,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<CategoryResponse>>
    getCategories(
            @PathVariable Long restaurantId) {

        return ResponseEntity.ok(
                categoryService
                        .getCategoriesByRestaurant(restaurantId)
        );
    }
}