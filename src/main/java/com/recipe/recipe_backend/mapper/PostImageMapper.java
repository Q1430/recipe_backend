package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.entity.PostImage;
import com.recipe.recipe_backend.entity.PostImageExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface PostImageMapper {
    long countByExample(PostImageExample example);

    int deleteByExample(PostImageExample example);

    int deleteByPrimaryKey(Long id);

    int insert(PostImage row);

    int insertSelective(PostImage row);

    List<PostImage> selectByExample(PostImageExample example);

    PostImage selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") PostImage row, @Param("example") PostImageExample example);

    int updateByExample(@Param("row") PostImage row, @Param("example") PostImageExample example);

    int updateByPrimaryKeySelective(PostImage row);

    int updateByPrimaryKey(PostImage row);

    List<PostImage> selectByPostIds(@Param("postIds") List<Long> postIds);
}