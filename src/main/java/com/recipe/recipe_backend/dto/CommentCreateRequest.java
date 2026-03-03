package com.recipe.recipe_backend.dto;

import lombok.Data;

@Data
public class CommentCreateRequest {
    // 评论内容
    private String content;

    // 关联的帖子ID (如果是给帖子评论)
    private Long postId;

    // 关联的菜谱ID (如果是给菜谱评论)
    private Long recipeId;
}