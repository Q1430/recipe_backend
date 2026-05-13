package com.recipe.recipe_backend.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.CommentCreateRequest;
import com.recipe.recipe_backend.dto.CommentDto;
import com.recipe.recipe_backend.entity.Comment;
import com.recipe.recipe_backend.mapper.CommentMapper;
import com.recipe.recipe_backend.utils.BusinessException;
import com.recipe.recipe_backend.utils.CommentType;
import com.recipe.recipe_backend.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;

    /**
     * 发表评论
     */
    @Transactional
    public void createComment(CommentCreateRequest commentCreateRequest) {
        Long userId = SecurityUtils.getCurrentUserId();

        //简单的参数校验，postID和userId不能同时为空
        if(commentCreateRequest.getPostId() == null && commentCreateRequest.getRecipeId() == null){
            throw new RuntimeException("评论目标不能为空");
        }

        Comment comment = new Comment();
        comment.setContent(commentCreateRequest.getContent());
        comment.setPostId(commentCreateRequest.getPostId());
        comment.setRecipeId(commentCreateRequest.getRecipeId());
        comment.setUserId(userId);
        comment.setCreatedAt(LocalDateTime.now());
        commentMapper.insert(comment);
    }

    /**
     * 分页获取评论
     * @param type
     * @param targetId
     * @param page
     * @param size
     * @return
     */
    public PageInfo<CommentDto> getComments(CommentType type, Long targetId, int page, int size) {
        PageHelper.startPage(page, size);

        List<CommentDto> list;
        if(type.equals(CommentType.POST)){
            list = commentMapper.selectByPostId(targetId);
        }else if(type.equals(CommentType.RECIPE)){
            list = commentMapper.selectByRecipeId(targetId);
        }else {
            throw new RuntimeException("未知的类型");
        }

        return new PageInfo<>(list);
    }


    public void deleteComment(Long commentId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        Comment comment = commentMapper.selectByPrimaryKey(commentId);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        if (!comment.getUserId().equals(currentUserId)) {
            throw new BusinessException(403, "无权删除他人的评论");
        }

        commentMapper.deleteByPrimaryKey(commentId);
    }



}
