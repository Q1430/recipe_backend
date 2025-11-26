package com.recipe.recipe_backend.controller;

import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.RecipeDetailDto;
import com.recipe.recipe_backend.dto.RecipeDto;
import com.recipe.recipe_backend.service.RecipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    /**
     * 获取菜谱列表 (支持分页)
     * URL 示例: GET /api/recipes?page=1&size=10
     */
    @GetMapping
    public ResponseEntity<PageInfo<RecipeDto>> getRecipeList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(recipeService.getRecipeList(page, size));
    }

    /**
     * 获取最近更新的菜谱 (简单版，用于首页展示)
     * URL 示例: GET /api/recipes/recent
     */
//    @GetMapping("/recent")
//    public ResponseEntity<List<RecipeDto>> getRecentRecipes() {
//        return ResponseEntity.ok(recipeService.getRecentRecipes());
//    }

    /**
     * 获取菜谱详情
     * URL 示例: GET /api/recipes/123
     */
    @GetMapping("/{id}")
    public ResponseEntity<RecipeDetailDto> getRecipeDetail(@PathVariable Long id) {
        RecipeDetailDto detail = recipeService.getRecipeDetail(id);
        if (detail == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(detail);
    }
}