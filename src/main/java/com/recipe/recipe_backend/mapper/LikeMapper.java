package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.entity.Like;
import com.recipe.recipe_backend.entity.LikeExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface LikeMapper {
    long countByExample(LikeExample example);

    int deleteByExample(LikeExample example);

    int deleteByPrimaryKey(Long id);

    int insert(Like row);

    int insertSelective(Like row);

    List<Like> selectByExample(LikeExample example);

    Like selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") Like row, @Param("example") LikeExample example);

    int updateByExample(@Param("row") Like row, @Param("example") LikeExample example);

    int updateByPrimaryKeySelective(Like row);

    int updateByPrimaryKey(Like row);

    int countByUserIdAndPostId(Long userId, Long postId);

    void deleteByUserIdAndPostId(Long userId, Long postId);
}