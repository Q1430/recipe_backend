package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.entity.Ingredient;
import com.recipe.recipe_backend.entity.IngredientExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface IngredientMapper {
    long countByExample(IngredientExample example);

    int deleteByExample(IngredientExample example);

    int deleteByPrimaryKey(Long id);

    int insert(Ingredient row);

    int insertSelective(Ingredient row);

    List<Ingredient> selectByExample(IngredientExample example);

    Ingredient selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") Ingredient row, @Param("example") IngredientExample example);

    int updateByExample(@Param("row") Ingredient row, @Param("example") IngredientExample example);

    int updateByPrimaryKeySelective(Ingredient row);

    int updateByPrimaryKey(Ingredient row);

    List<Ingredient> selectByName(String ingredientName);

    List<Ingredient> selectAll();
}