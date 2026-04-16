package com.recipe.recipe_backend.controller;

import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.PostCreateRequest;
import com.recipe.recipe_backend.dto.PostDto;
import com.recipe.recipe_backend.dto.PostUpdateRequest;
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
    @PostMapping("/createpost")
    public ResponseEntity<?> createPost(@RequestBody PostCreateRequest request) {
        System.out.println("收到发帖请求: " + request);
        postService.createPost(request);
        return ResponseEntity.ok(Map.of("message", "Post created successfully"));
    }
    /**
     * 获取广场列表
     * GET /api/posts?page=1&size=10&sortBy=newest
     * sortBy 可选值jiang浏览，默认）| last_comment（最近评论）
     */
    @GetMapping
    public ResponseEntity<PageInfo<PostDto>> getPostList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "most_viewed") String sortBy
    ) {
        return ResponseEntity.ok(postService.getPostList(page, size, sortBy));
    }

    /**
     * 删除帖子
     * @param id
     * @return
     */
    @DeleteMapping("/post/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.ok(Map.of("message", "Post deleted successfully"));
    }


    /**
     * 用户名+标题搜索帖子
     * @param keyword
     * @param page
     * @param size
     * @return
     */
    @GetMapping("/searchpost")
    public ResponseEntity<PageInfo<PostDto>> searchPosts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(postService.searchPosts(keyword,page, size));
    }

    /**
     * 查询我的帖子
     * @param page
     * @param size
     * @return
     */
    @GetMapping("/myposts")
    public ResponseEntity<PageInfo<PostDto>> getMyPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(postService.getMyPosts(page, size));
    }

    /**
     * 获取帖子详情
     * GET /api/posts/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPostDetail(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPostDetail(id));
    }

    /**
     * 编辑帖子（仅限本人）
     * PUT /api/posts/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePost(
            @PathVariable Long id,
            @RequestBody PostUpdateRequest request) {
        postService.updatePost(id, request);
        return ResponseEntity.ok(Map.of("message", "帖子更新成功"));
    }

}
