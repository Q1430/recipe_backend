package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.entity.UserFavorite;
import com.recipe.recipe_backend.entity.UserFavoriteExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserFavoriteMapper {
    long countByExample(UserFavoriteExample example);

    int deleteByExample(UserFavoriteExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UserFavorite row);

    int insertSelective(UserFavorite row);

    List<UserFavorite> selectByExample(UserFavoriteExample example);

    UserFavorite selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") UserFavorite row, @Param("example") UserFavoriteExample example);

    int updateByExample(@Param("row") UserFavorite row, @Param("example") UserFavoriteExample example);

    int updateByPrimaryKeySelective(UserFavorite row);

    int updateByPrimaryKey(UserFavorite row);
}