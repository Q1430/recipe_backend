package com.recipe.recipe_backend.controller;

import com.recipe.recipe_backend.entity.RecipeAiAnalysis;
import com.recipe.recipe_backend.service.RecipeAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final RecipeAnalysisService analysisService;

    /**
     * 分析菜谱营养
     * POST /api/ai/analyze?recipeId=123
     */
    @PostMapping("/analyze")
    public ResponseEntity<RecipeAiAnalysis> analyze(@RequestParam Long recipeId) {
        return ResponseEntity.ok(analysisService.recipeAiAnalysis(recipeId));
    }
}