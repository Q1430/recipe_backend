package com.recipe.recipe_backend.controller;

import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.CommentCreateRequest;
import com.recipe.recipe_backend.dto.CommentDto;
import com.recipe.recipe_backend.service.CommentService;
import com.recipe.recipe_backend.utils.CommentType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /**
     * 发表评论（需要登录）
     * @param comment
     * @return
     */
    @PostMapping
    public ResponseEntity<?> createComment(@RequestBody CommentCreateRequest comment) {
        commentService.createComment(comment);
        return ResponseEntity.ok(Map.of("message", "评论发布成功"));
    }

    /**
     * 获取评论列表
     * GET /api/comments?type=post&id=1&page=1&size=10
     * GET /api/comments?type=recipe&id=52808&page=1&size=10
     * @param type
     * @param id
     * @param page
     * @param size
     * @return
     */
    @GetMapping
    public ResponseEntity<PageInfo<CommentDto>> getComments(
            @RequestParam CommentType type,//post/recipe
            @RequestParam Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(commentService.getComments(type, id, page, size));
    }

    /**
     * 删除评论（仅限本人）
     * DELETE /api/comments/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.ok(Map.of("message", "评论已删除"));
    }

}
