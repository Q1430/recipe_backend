package com.recipe.recipe_backend.controller;

import com.recipe.recipe_backend.dto.RecipeDto;
import com.recipe.recipe_backend.service.SmartKitchenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/smart-kitchen")
@RequiredArgsConstructor
public class SmartKitchenController {
    private final SmartKitchenService smartKitchenService;

    /**
     * 根据我的冰箱推荐
     * @return ResponseEntity<List<RecipeDto>>
     */
    @GetMapping("/recommend-by-pantry")
    public ResponseEntity<List<RecipeDto>> recommendByPantry() {
        return ResponseEntity.ok(smartKitchenService.recommendRecipes());

    }

    /**
     * 根据选中的食材推荐
     * @param ingredients
     * @return ResponseEntity<List<RecipeDto>>
     */
    @PostMapping("/recommend-by-ids")
    public ResponseEntity<List<RecipeDto>> recommendByIngredients(@RequestBody List<Long> ingredients) {
        return ResponseEntity.ok(smartKitchenService.recommendBySelectedIngredients(ingredients));
    }
}
