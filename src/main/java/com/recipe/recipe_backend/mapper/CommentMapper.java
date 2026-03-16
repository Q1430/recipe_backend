package com.recipe.recipe_backend.mapper;

import com.recipe.recipe_backend.dto.CommentDto;
import com.recipe.recipe_backend.entity.Comment;
import com.recipe.recipe_backend.entity.CommentExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CommentMapper {
    long countByExample(CommentExample example);

    int deleteByExample(CommentExample example);

    int deleteByPrimaryKey(Long id);

    int insert(Comment row);

    int insertSelective(Comment row);

    List<Comment> selectByExample(CommentExample example);

    Comment selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("row") Comment row, @Param("example") CommentExample example);

    int updateByExample(@Param("row") Comment row, @Param("example") CommentExample example);

    int updateByPrimaryKeySelective(Comment row);

    int updateByPrimaryKey(Comment row);

//    int selectOwnerIdByCommentId(Long id);

    // 获取帖子评论列表
    List<CommentDto> selectByPostId(Long postId);

    // 获取菜谱评论列表
    List<CommentDto> selectByRecipeId(Long recipeId);
}