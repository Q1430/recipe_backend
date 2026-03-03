package com.recipe.recipe_backend.service;

import com.google.gson.Gson;
import com.recipe.recipe_backend.entity.Recipe;
import com.recipe.recipe_backend.entity.RecipeAiAnalysis;
import com.recipe.recipe_backend.entity.RecipeIngredient;
import com.recipe.recipe_backend.mapper.IngredientMapper;
import com.recipe.recipe_backend.mapper.RecipeAiAnalysisMapper;
import com.recipe.recipe_backend.mapper.RecipeIngredientMapper;
import com.recipe.recipe_backend.mapper.RecipeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecipeAnalysisService {

    private final RecipeAiAnalysisMapper recipeAiAnalysisMapper;
    private final RecipeMapper recipeMapper;
    private final RecipeIngredientMapper recipeIngredientMapper;
    private final GeminiService geminiService;
    private final Gson gson;
    private final IngredientMapper ingredientMapper;


    @Transactional
    public RecipeAiAnalysis recipeAiAnalysis(Long recipeId) {
        log.info("=== [分析] 收到请求, RecipeID: {} ===", recipeId);
        //先查缓存
        RecipeAiAnalysis cached = recipeAiAnalysisMapper.selectByRecipeId(recipeId);
        if (cached != null) {
            log.info("=== [分析] 命中数据库缓存，直接返回 (极速模式) ===");
            return cached;
        }
        log.info("--- [分析] 缓存未命中，准备调用 AI ---");

        //准备数据
        Recipe recipe = recipeMapper.selectByPrimaryKey(recipeId);
        List<RecipeIngredient> recipeIngredients = recipeIngredientMapper.selectByRecipeId(recipeId);

        String ingredientsStr = recipeIngredients.stream()
                .map(i -> i.getAmount()+ " " + getIngredientName(i.getIngredientId()))
                .collect(Collectors.joining(", "));
        //调用AI
        log.info("--- [分析] 数据准备就绪，开始调用 GeminiService... ---");
        String jsonResult = geminiService.analyzeRecipe(recipe.getTitle(), ingredientsStr);
        jsonResult = jsonResult.replace("```json","").replace("```","").trim();

        //解析并保存
        try {
            RecipeAiAnalysis analysis = gson.fromJson(jsonResult, RecipeAiAnalysis.class);
            analysis.setRecipeId(recipeId);

            recipeAiAnalysisMapper.insert(analysis);
            log.info("=== [分析] 结果已存入数据库，流程结束 ===");
            return analysis;
        } catch (Exception e) {
            log.error("!!! [分析] 结果解析或入库失败", e);
            throw new RuntimeException("AI 分析结果解析失败");
        }

    }

    //根据Id查食材名
    private String getIngredientName(Long id){ return ingredientMapper.selectByPrimaryKey(id).getName(); }
}
