package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.entity.RecipeIngredient;
import com.recipe.recipe_backend.entity.RecipeIngredientExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface RecipeIngredientMapper {
    long countByExample(RecipeIngredientExample example);

    int deleteByExample(RecipeIngredientExample example);

    int deleteByPrimaryKey(Long id);

    int insert(RecipeIngredient row);

    int insertSelective(RecipeIngredient row);

    List<RecipeIngredient> selectByExample(RecipeIngredientExample example);

    RecipeIngredient selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") RecipeIngredient row, @Param("example") RecipeIngredientExample example);

    int updateByExample(@Param("row") RecipeIngredient row, @Param("example") RecipeIngredientExample example);

    int updateByPrimaryKeySelective(RecipeIngredient row);

    int updateByPrimaryKey(RecipeIngredient row);

    List<RecipeIngredient> selectByRecipeId(@Param("recipeId") Long recipeId);
}