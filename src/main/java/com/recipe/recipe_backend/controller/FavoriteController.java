package com.recipe.recipe_backend.controller;

import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.RecipeDto;
import com.recipe.recipe_backend.entity.Recipe;
import com.recipe.recipe_backend.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {
    private final FavoriteService favoriteService;

    /**
     * 切换收藏状态
     * POST /api/favorites/toggle?recipeId=123
     */
    @PostMapping("toggle")
    public ResponseEntity<?> toggleFavorite(@RequestParam Long recipeId) {
        boolean isFavorite = favoriteService.toggleFavorite(recipeId);
        return ResponseEntity.ok(Map.of("isFavorite", isFavorite)) ;
    }

    /**
     * 获取我的收藏列表
     * GET /api/favorites
     */
    @GetMapping
    public ResponseEntity<PageInfo<RecipeDto>> getFavorites(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(favoriteService.getMyFavorites(page, size));
    }

    /**
     * 检查菜谱是否已收藏
     * GET /api/favorites/check?recipeId=123
     */
    @GetMapping("/check")
    public ResponseEntity<?> checkFavorite(@RequestParam Long recipeId) {
        return ResponseEntity.ok(favoriteService.isFavorite(recipeId));
    }
}
