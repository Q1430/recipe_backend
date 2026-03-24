package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.entity.Recipe;
import com.recipe.recipe_backend.entity.RecipeExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface RecipeMapper {
    long countByExample(RecipeExample example);

    int deleteByExample(RecipeExample example);

    int deleteByPrimaryKey(Long id);

    int insert(Recipe row);

    int insertSelective(Recipe row);

    List<Recipe> selectByExampleWithBLOBs(RecipeExample example);

    List<Recipe> selectByExample(RecipeExample example);

    Recipe selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") Recipe row, @Param("example") RecipeExample example);

    int updateByExampleWithBLOBs(@Param("row") Recipe row, @Param("example") RecipeExample example);

    int updateByExample(@Param("row") Recipe row, @Param("example") RecipeExample example);

    int updateByPrimaryKeySelective(Recipe row);

    int updateByPrimaryKeyWithBLOBs(Recipe row);

    int updateByPrimaryKey(Recipe row);

    List<Recipe> selectAll();

    List<Recipe> searchByIngredientIds(@Param("ingredientIds") List<Long> ingredientIds);

    List<Recipe> searchByKeyword(@Param("keyword") String keyword);

    List<String> getAllCategories();

    List<Recipe> selectByCategories(List<String> categories);

    List<Recipe> selectRandom();
    //原子自增浏览量，避免并发问题
    void incrementViewCount(Long id);
    //按热度排序（like_count 优先，view_count 次之）
    List<Recipe> selectPopular();



}