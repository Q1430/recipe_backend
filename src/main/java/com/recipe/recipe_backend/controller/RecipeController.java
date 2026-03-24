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

    /**
     * 获取所有分类
     * @return
     */
    @GetMapping("allcategories")
    public ResponseEntity<List<String>> getAllCategories(
    ) {
        return ResponseEntity.ok(recipeService.getAllCategories());
    }

    /**
     * 按分类获取菜谱
     * @param categories
     * @param page
     * @param size
     * @return
     */
    @GetMapping("/categories")
    public ResponseEntity<PageInfo<RecipeDto>> getRecipesByCategories(
            @RequestParam List<String> categories,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(recipeService.getRecipesByCategories(categories, page, size));
    }

    /**
     * 随机10道菜
     * @param page
     * @param size
     * @return
     */
    @GetMapping("/random")
    public PageInfo<RecipeDto> getRandom(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return recipeService.getRandomRecipes(page, size);
    }

    /**
     * 通过关键词搜索菜谱
     * @param keyword
     * @param page
     * @param size
     * @return
     */
    @GetMapping("/search/{keyword}")
    public PageInfo<RecipeDto> searchByKeyWord(
            @PathVariable String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return recipeService.searchRecipes(keyword, page, size);
    }

    /**
     * 同通过食材搜索
     * @param ingredientIds
     * @param page
     * @param size
     * @return
     */
    @GetMapping("/byingredients")
    public ResponseEntity<PageInfo<RecipeDto>> searchByIngredients(
            @RequestParam List<Long> ingredientIds,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(recipeService.searchRecipesByIngredients(ingredientIds, page, size));
    }

    @GetMapping("/popular")
    public ResponseEntity<PageInfo<RecipeDto>> getPopularRecipes(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(recipeService.getPopularRecipes(page, size));
    }

}