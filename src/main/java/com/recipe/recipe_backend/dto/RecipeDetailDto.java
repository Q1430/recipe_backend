package com.recipe.recipe_backend.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class RecipeDetailDto extends RecipeDto {
    private String videoUrl;
    private String instructions; // 原始长文本
    private String area; // 地区

    // 聚合的子列表
    private List<RecipeStepDto> steps;
    private List<RecipeIngredientDto> ingredients;
}