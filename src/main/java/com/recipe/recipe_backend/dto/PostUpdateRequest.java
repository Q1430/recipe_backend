package com.recipe.recipe_backend.dto;

import lombok.Data;

@Data
public class PostUpdateRequest {
    private String title;
    private String content;
}
