package com.recipe.recipe_backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class PostCreateRequest {
    private String title;
    private String content;
    private Long relatedRecipeId;
    private List<String> imageUrls;
}
