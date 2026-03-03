package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.entity.RecipeAiAnalysis;
import com.recipe.recipe_backend.entity.RecipeAiAnalysisExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.type.LongTypeHandler;

public interface RecipeAiAnalysisMapper {
    long countByExample(RecipeAiAnalysisExample example);

    int deleteByExample(RecipeAiAnalysisExample example);

    int deleteByPrimaryKey(Long id);

    int insert(RecipeAiAnalysis row);

    int insertSelective(RecipeAiAnalysis row);

    List<RecipeAiAnalysis> selectByExampleWithBLOBs(RecipeAiAnalysisExample example);

    List<RecipeAiAnalysis> selectByExample(RecipeAiAnalysisExample example);

    RecipeAiAnalysis selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") RecipeAiAnalysis row, @Param("example") RecipeAiAnalysisExample example);

    int updateByExampleWithBLOBs(@Param("row") RecipeAiAnalysis row, @Param("example") RecipeAiAnalysisExample example);

    int updateByExample(@Param("row") RecipeAiAnalysis row, @Param("example") RecipeAiAnalysisExample example);

    int updateByPrimaryKeySelective(RecipeAiAnalysis row);

    int updateByPrimaryKeyWithBLOBs(RecipeAiAnalysis row);

    int updateByPrimaryKey(RecipeAiAnalysis row);

    RecipeAiAnalysis selectByRecipeId(Long recipeId);
}