package com.recipe.recipe_backend.service;

import com.recipe.recipe_backend.entity.Ingredient;
import com.recipe.recipe_backend.mapper.IngredientMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IngredientService {
    private final IngredientMapper ingredientMapper;

    /**
     * 模糊匹配
     * @param ingredientName
     * @return
     */
    public List<Ingredient> searchIngredients (String ingredientName) {
        return ingredientMapper.selectByName(ingredientName);
    }

    public List<Ingredient> getAllIngredients () {
        return ingredientMapper.selectAll();
    }


}
