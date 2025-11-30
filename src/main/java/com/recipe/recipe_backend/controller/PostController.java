package com.recipe.recipe_backend.controller;

import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.PostCreateRequest;
import com.recipe.recipe_backend.dto.PostDto;
import com.recipe.recipe_backend.entity.Post;
import com.recipe.recipe_backend.service.PostService;
import io.minio.MakeBucketArgs;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    /**
     * 发布帖子
     * POST /api/posts
     */
    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody PostCreateRequest request) {
        System.out.println("收到发帖请求: " + request);
        postService.createPost(request);
        return ResponseEntity.ok(Map.of("message", "Post created successfully"));
    }
    /**
     * 获取广场列表
     * GET /api/posts?page=1&size=10
     */
    @GetMapping
    public ResponseEntity<PageInfo<PostDto>> getPostList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(postService.getPostList(page, size));
    }
}
