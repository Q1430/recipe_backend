package com.recipe.recipe_backend.service;

import com.recipe.recipe_backend.entity.Like;
import com.recipe.recipe_backend.entity.Post;
import com.recipe.recipe_backend.mapper.LikeMapper;
import com.recipe.recipe_backend.mapper.PostMapper;
import com.recipe.recipe_backend.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeService {
    private final LikeMapper likeMapper;
    private final PostMapper postMapper;

    /**
     * 切换帖子点赞状态
     * @param postId
     * @return true=点赞成功，false=取消点赞
     */
    @Transactional
    public boolean togglePostLike(Long postId) {
        Long userId = SecurityUtils.getCurrentUserId();

        //检查是否已点赞
        Integer count = likeMapper.countByUserIdAndPostId(userId, postId);
        //获取帖子当前信息
        Post post = postMapper.selectByPrimaryKey(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        if (count > 0) {
            //取消点赞
            likeMapper.deleteByUserIdAndPostId(userId,postId);
            //更新帖子点赞数-1
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            postMapper.updateByPrimaryKeySelective(post);
            return false;
        }else  {
            Like like = new Like();
            like.setUserId(userId);
            like.setPostId(postId);
            likeMapper.insert(like);
            //更新帖子点赞数+1
            post.setLikeCount(post.getLikeCount() + 1);
            postMapper.updateByPrimaryKeySelective(post);
            return true;
        }
    }

    /**
     * 检查收藏状态
     * @param postId
     * @return
     */

    public boolean isPostLike(Long postId) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            return likeMapper.countByUserIdAndPostId(userId, postId) > 0;
        }catch (Exception e){
            return false;
        }
    }
}
