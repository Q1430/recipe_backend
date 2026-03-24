package com.recipe.recipe_backend.controller;

import com.recipe.recipe_backend.entity.Ingredient;
import com.recipe.recipe_backend.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    /**
     * 搜索食材
     * @param ingredientName
     * @return
     */
    @GetMapping("search")
    public ResponseEntity<List<Ingredient>> searchByName(@RequestParam String ingredientName) {
        return ResponseEntity.ok(ingredientService.searchIngredients(ingredientName));
    }


    /**
     * 获取所有食材
     * @return
     */
    @GetMapping("allingredients")
    public ResponseEntity<List<Ingredient>> searchAllIngredients() {
        return ResponseEntity.ok(ingredientService.getAllIngredients());
    }


}
