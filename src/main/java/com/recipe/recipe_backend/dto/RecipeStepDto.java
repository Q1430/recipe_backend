package com.recipe.recipe_backend.dto;

import lombok.Data;

@Data
public class RecipeStepDto {
    private String stepOrder;
    private String content;
    private String imageUrl;

}
