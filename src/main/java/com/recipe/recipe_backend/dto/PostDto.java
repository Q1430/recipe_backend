package com.recipe.recipe_backend.dto;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class PostDto {
    private Long id;
    private String title;
    private String content;
    private Integer likeCount;
    private Integer viewCount;
    private Date createdAt;

    // 关联的菜谱ID (如果前端需要展示关联菜谱的更多信息，这里也可以改成 RecipeDto)
    private Long relatedRecipeId;

    // 作者信息
    private UserSimpleDto author;

    // 图片 URL 列表
    private List<String> imageUrls;

    // 当前用户是否点赞了该帖子 (预留字段，后续实现点赞功能时用)
    private Boolean isLiked = false;
}