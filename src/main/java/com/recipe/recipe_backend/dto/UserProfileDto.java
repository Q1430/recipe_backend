package com.recipe.recipe_backend.dto;

import lombok.Data;

@Data
public class UserProfileDto {
    private Long id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String bio;
}