package com.recipe.recipe_backend.dto;

import lombok.Data;

@Data
public class RecipeDto {
    private Long id;
    private String title;
    private String description;
    private String coverImageUrl;
    private String difficulty;
    private Integer cookingTime;
    private String category;
    private Integer viewCount;
    private Integer likeCount;
}