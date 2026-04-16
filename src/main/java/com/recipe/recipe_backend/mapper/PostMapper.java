package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.dto.PostDto;
import com.recipe.recipe_backend.entity.Post;
import com.recipe.recipe_backend.entity.PostExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface PostMapper {
    long countByExample(PostExample example);

    int deleteByExample(PostExample example);

    int deleteByPrimaryKey(Long id);

    int insert(Post row);

    int insertSelective(Post row);

    List<Post> selectByExampleWithBLOBs(PostExample example);

    List<Post> selectByExample(PostExample example);

    Post selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") Post row, @Param("example") PostExample example);

    int updateByExampleWithBLOBs(@Param("row") Post row, @Param("example") PostExample example);

    int updateByExample(@Param("row") Post row, @Param("example") PostExample example);

    int updateByPrimaryKeySelective(Post row);

    int updateByPrimaryKeyWithBLOBs(Post row);

    int updateByPrimaryKey(Post row);

    List<PostDto> selectPostWithUser(@Param("sortBy") String sortBy);

    List<PostDto> searchPosts(@Param("keyword") String username);

    List<PostDto> selectPostsByUserId(Long userId);

    // 根据 ID 查询单个帖子（带作者信息，返回 DTO）
    PostDto selectPostByIdWithUser(@Param("id") Long id);

    // 帖子浏览量原子自增
    void incrementPostViewCount(Long id);

}