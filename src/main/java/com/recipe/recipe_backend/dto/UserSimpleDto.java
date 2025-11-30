package com.recipe.recipe_backend.dto;

import lombok.Data;

@Data
public class UserSimpleDto {

    private Long id;
    private String username;
    private String nickname;
    private String avatarUrl;
}
