package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.entity.RecipeStep;
import com.recipe.recipe_backend.entity.RecipeStepExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface RecipeStepMapper {
    long countByExample(RecipeStepExample example);

    int deleteByExample(RecipeStepExample example);

    int deleteByPrimaryKey(Long id);

    int insert(RecipeStep row);

    int insertSelective(RecipeStep row);

    List<RecipeStep> selectByExampleWithBLOBs(RecipeStepExample example);

    List<RecipeStep> selectByExample(RecipeStepExample example);

    RecipeStep selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") RecipeStep row, @Param("example") RecipeStepExample example);

    int updateByExampleWithBLOBs(@Param("row") RecipeStep row, @Param("example") RecipeStepExample example);

    int updateByExample(@Param("row") RecipeStep row, @Param("example") RecipeStepExample example);

    int updateByPrimaryKeySelective(RecipeStep row);

    int updateByPrimaryKeyWithBLOBs(RecipeStep row);

    int updateByPrimaryKey(RecipeStep row);

    List<RecipeStep> selectByRecipeId(@Param("recipeId") Long recipeId);
}