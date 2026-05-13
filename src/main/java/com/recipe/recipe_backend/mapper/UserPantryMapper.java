package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.dto.PantryDto;
import com.recipe.recipe_backend.entity.Ingredient;
import com.recipe.recipe_backend.entity.UserPantry;
import com.recipe.recipe_backend.entity.UserPantryExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserPantryMapper {
    long countByExample(UserPantryExample example);

    int deleteByExample(UserPantryExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UserPantry row);

    int insertSelective(UserPantry row);

    List<UserPantry> selectByExample(UserPantryExample example);

    UserPantry selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") UserPantry row, @Param("example") UserPantryExample example);

    int updateByExample(@Param("row") UserPantry row, @Param("example") UserPantryExample example);

    int updateByPrimaryKeySelective(UserPantry row);

    int updateByPrimaryKey(UserPantry row);

    List<PantryDto> selectPantryByUserId(Long userId);

    UserPantry selectByUserIdAndIngredientId(@Param("userId") Long userId, @Param("ingredientId") Long ingredientId);

    UserPantry selectByUserIdAndPantryId(@Param("userId") Long userId, @Param("id") Long id);

    int updateByIngredientIdSelective(@Param("ingredientId") Long ingredientId);

    int deleteByUserIdAndPantryId(@Param("userId") Long userId, @Param("id") Long id);

}