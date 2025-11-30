package com.recipe.recipe_backend.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.PostCreateRequest;
import com.recipe.recipe_backend.dto.PostDto;
import com.recipe.recipe_backend.entity.Post;
import com.recipe.recipe_backend.entity.PostImage;
import com.recipe.recipe_backend.mapper.LikeMapper;
import com.recipe.recipe_backend.mapper.PostImageMapper;
import com.recipe.recipe_backend.mapper.PostMapper;
import com.recipe.recipe_backend.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostMapper postMapper;
    private final PostImageMapper postImageMapper;
    private final LikeMapper likeMapper;

    /**
     * 发布帖子
     */
    @Transactional(rollbackFor = Exception.class)//保证帖子和图片同时成功或同时失败
    public void createPost(PostCreateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();

        //构建并保存帖子主体
        Post post = new Post();
        post.setUserId(userId);
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setRelatedRecipeId(request.getRelatedRecipeId());
        //初始化计数器
        post.setViewCount(0);
        post.setLikeCount(0);

        postMapper.insert(post);
        System.out.println("Post插入成功，ID为: " + post.getId());

        //保存关联图片
        List<String> imageUrls = request.getImageUrls();
        System.out.println("收到的图片列表: " + imageUrls);
        if (imageUrls != null || imageUrls.isEmpty()) {
            System.out.println("准备插入 " + imageUrls.size() + " 张图片...");
            for (int i = 0; i< imageUrls.size(); i++) {
                PostImage postImage = new PostImage();
                postImage.setPostId(post.getId());
                postImage.setImageUrl(imageUrls.get(i));
                postImage.setSortOrder(i);
                System.out.println("正在插入图片: " + imageUrls);

                postImageMapper.insert(postImage);
            }
        }else {
            System.out.println("图片列表为空，跳过图片插入。");
        }
    }
    /**
     * 查询所有帖子
     */
    public PageInfo<PostDto> getPostList(int page, int pageSize) {
        Long userId = null;
        try {
            userId = SecurityUtils.getCurrentUserId();
        }catch (Exception e){
            //用户未登录忽略
        }

        PageHelper.startPage(page, pageSize);
        List<PostDto> postDto = postMapper.selectPostWithUser();
        //如果没有数据，直接返回空对象
        if (postDto == null) {
            return new PageInfo<>();
        }

        //提取本页所有帖子的Id,用于批量查询图片
        List<Long> postIds = postDto.stream().map(PostDto::getId).collect(Collectors.toList());
        List<PostImage> postImageList = postImageMapper.selectByPostIds(postIds);

        //将图片按PostId分组
        Map<Long,List<PostImage>> postImageMap = postImageList.stream()
                .collect(Collectors.groupingBy(PostImage::getPostId));

        //将图片列表组装回PostDto对象中
        for(PostDto dto : postDto) {
            List<PostImage> images =   postImageMap.get(dto.getId());
            if(images != null) {
                List<String> imageUrls = images.stream()
                        .map(PostImage::getImageUrl)
                        .toList();
                dto.setImageUrls(imageUrls);
            }else  {
                dto.setImageUrls(new ArrayList<>());
            }
            if (userId != null) {
                // 这里为了性能，可以做批量查询优化，但先用循环简单实现
                boolean isLike = likeMapper.countByUserIdAndPostId(userId, dto.getId()) > 0;
                dto.setIsLiked(true);
            }else  {
                dto.setIsLiked(false);
            }
        }
        //返回最后在那个组装好的分页结果
        return new PageInfo<>(postDto);
    }
}
