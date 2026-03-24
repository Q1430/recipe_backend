package com.recipe.recipe_backend.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String nickname;
    private String avatarUrl;
    private String bio;//原为区分角色权限，现在暂时当作个性签名了，不用区分角色权限了
}