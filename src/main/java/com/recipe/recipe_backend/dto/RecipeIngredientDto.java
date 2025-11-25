package com.recipe.recipe_backend.dto;

import lombok.Data;

@Data
public class RecipeIngredientDto {
    private String name;
    private String amount;
    private String note;
}
