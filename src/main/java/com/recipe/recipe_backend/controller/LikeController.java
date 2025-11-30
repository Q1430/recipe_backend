package com.recipe.recipe_backend.controller;

import com.recipe.recipe_backend.service.LikeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    /**
     * 帖子点赞或取消
     * POST /api/likes/post/toggle?postId=123
     * @param postId
     * @return
     */
    @PostMapping("/post/toggle")
    public ResponseEntity<?> toggleLike(@RequestParam Long postId) {
        boolean isLiked = likeService.togglePostLike(postId);
        return ResponseEntity.ok(Map.of("isLiked", isLiked));
    }




}
