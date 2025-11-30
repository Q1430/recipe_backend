package com.recipe.recipe_backend.service;

import com.recipe.recipe_backend.dto.PantryDto;
import com.recipe.recipe_backend.dto.RecipeDto;
import com.recipe.recipe_backend.entity.Recipe;
import com.recipe.recipe_backend.mapper.RecipeMapper;
import com.recipe.recipe_backend.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SmartKitchenService {



    private final RecipeMapper recipeMapper;
    private final PantryService pantryService;

    /**
     * 根据用户冰箱食材推荐菜谱
     * 排序：
     * 完全匹配优先：能用掉用户最多食材的菜谱排前面。
     * 缺料最少优先：用户只需要额外买最少食材就能做的菜排前面。
     * @return List<RecipeDto>
     */

    public List<RecipeDto> recommendRecipes(){
        Long userId = SecurityUtils.getCurrentUserId();
        List<Long> myIngredients = pantryService.selectByUserId().stream()
                .map(PantryDto::getIngredientId)
                .toList();

        if(myIngredients.isEmpty()){
            return List.of();//冰箱是空的返回空列表
        }
        List<Recipe> recipes = recipeMapper.searchByIngredientIds(myIngredients);
        return recipes.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<RecipeDto> recommendBySelectedIngredients(List<Long> selectedIngredientIds){
        if(selectedIngredientIds.isEmpty()){
            return List.of();
        }
        List<Recipe> recipes = recipeMapper.searchByIngredientIds(selectedIngredientIds);
        return recipes.stream().map(this::convertToDto).collect(Collectors.toList());
    }





    //将Entity转为Dto
    private RecipeDto convertToDto(Recipe recipe) {
        RecipeDto dto = new RecipeDto();
        BeanUtils.copyProperties(recipe, dto);
        return dto;
    }
}
