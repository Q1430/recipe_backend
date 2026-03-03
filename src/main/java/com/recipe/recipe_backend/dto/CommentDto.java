package com.recipe.recipe_backend.dto;

import lombok.Data;

import java.util.Date;

@Data
public class CommentDto {
    private Long id;
    private String content;
    private Date createdAt;

    // 评论者的简要信息 (头像、昵称)
    private UserSimpleDto author;
}
