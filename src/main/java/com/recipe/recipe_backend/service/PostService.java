package com.recipe.recipe_backend.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.PostCreateRequest;
import com.recipe.recipe_backend.dto.PostDto;
import com.recipe.recipe_backend.dto.PostUpdateRequest;
import com.recipe.recipe_backend.entity.Post;
import com.recipe.recipe_backend.entity.PostImage;
import com.recipe.recipe_backend.mapper.LikeMapper;
import com.recipe.recipe_backend.mapper.PostImageMapper;
import com.recipe.recipe_backend.mapper.PostMapper;
import com.recipe.recipe_backend.utils.BusinessException;
import com.recipe.recipe_backend.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
        post.setCreatedAt(LocalDateTime.now());
        //初始化计数器
        post.setViewCount(0);
        post.setLikeCount(0);

        postMapper.insert(post);
        System.out.println("Post插入成功，ID为: " + post.getId());

        //保存关联图片（过滤掉无效条目）
        List<String> rawImageUrls = request.getImageUrls();
        List<String> imageUrls = rawImageUrls == null ? List.of() : rawImageUrls.stream()
                .filter(url -> url != null && url.startsWith("http"))
                .collect(Collectors.toList());

        if (imageUrls.size() > 9) {
            throw new BusinessException(400, "最多只能上传9张图片");
        }

        for (int i = 0; i < imageUrls.size(); i++) {
            PostImage postImage = new PostImage();
            postImage.setPostId(post.getId());
            postImage.setImageUrl(imageUrls.get(i));
            postImage.setSortOrder(i);
            postImageMapper.insert(postImage);
        }
    }
    // 合法的 sortBy 白名单，防止非法值传入
    private static final java.util.Set<String> VALID_SORT = java.util.Set.of(
            "newest", "most_liked", "most_viewed", "last_comment"
    );

    /**
     * 查询所有帖子
     * sortBy: newest | most_liked | most_viewed | last_comment
     */
    public PageInfo<PostDto> getPostList(int page, int pageSize, String sortBy) {
        if (!VALID_SORT.contains(sortBy)) {
            sortBy = "most_viewed";
        }

        Long userId = null;
        try {
            userId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            //用户未登录忽略
        }

        PageHelper.startPage(page, pageSize);
        List<PostDto> postDto = postMapper.selectPostWithUser(sortBy);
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
                dto.setIsLiked(isLike);
            }else  {
                dto.setIsLiked(false);
            }
        }
        //返回最后在那个组装好的分页结果
        return new PageInfo<>(postDto);
    }
    /**
     * 删帖
     */
    public void deletePost(Long postId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Post post = postMapper.selectByPrimaryKey(postId);

        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        if (post == null) {
            throw new BusinessException(404, "帖子不存在");
        }
        if (!post.getUserId().equals(userId)){
            throw new BusinessException(403, "您没有权限删除他人的帖子");
        }

        postMapper.deleteByPrimaryKey(postId);
    }


    /**
     * 搜索帖子（标题+用户名）
     */
    public PageInfo<PostDto> searchPosts(String keyword, int page, int pageSize) {
        Long userId = null;
        try {
            userId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 未登录忽略
        }

        PageHelper.startPage(page, pageSize);
        List<PostDto> postDtoList = postMapper.searchPosts(keyword);

        // 组装图片和点赞
        assemblePostImagesAndLikeStatus(postDtoList, userId);

        return new PageInfo<>(postDtoList);
    }

    /**
     * 查询【当前登录用户】自己发布的所有帖子
     */
    public PageInfo<PostDto> getMyPosts(int page, int pageSize) {
        // 1. 获取当前登录用户ID（未登录会直接抛异常）
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        // 2. 分页
        PageHelper.startPage(page, pageSize);

        // 3. 调用 Mapper 查询当前用户的帖子
        List<PostDto> postDtoList = postMapper.selectPostsByUserId(userId);

        // 4. 组装图片、点赞状态（和你原有逻辑一样）
        assemblePostImagesAndLikeStatus(postDtoList, userId);

        return new PageInfo<>(postDtoList);
    }

    /**
     * 公共方法：给帖子列表组装图片 + 点赞状态
     */
    private void assemblePostImagesAndLikeStatus(List<PostDto> postDtoList, Long userId) {
        if (postDtoList == null || postDtoList.isEmpty()) {
            return;
        }

        // 批量查图片
        List<Long> postIds = postDtoList.stream().map(PostDto::getId).collect(Collectors.toList());
        List<PostImage> postImageList = postImageMapper.selectByPostIds(postIds);
        Map<Long, List<PostImage>> imageMap = postImageList.stream()
                .collect(Collectors.groupingBy(PostImage::getPostId));

        // 赋值
        for (PostDto dto : postDtoList) {
            // 图片
            List<PostImage> images = imageMap.get(dto.getId());
            if (images != null) {
                dto.setImageUrls(images.stream().map(PostImage::getImageUrl).toList());
            } else {
                dto.setImageUrls(new ArrayList<>());
            }
            // 点赞状态
            if (userId != null) {
                boolean isLiked = likeMapper.countByUserIdAndPostId(userId, dto.getId()) > 0;
                dto.setIsLiked(isLiked);
            } else {
                dto.setIsLiked(false);
            }
        }
    }

    /**
     * 获取单个帖子详情，同时浏览量 +1
     */
    public PostDto getPostDetail(Long postId) {
        PostDto postDto = postMapper.selectPostByIdWithUser(postId);
        if (postDto == null) {
            throw new BusinessException(404, "帖子不存在");
        }

        // 组装图片
        List<PostImage> images = postImageMapper.selectByPostIds(List.of(postId));
        postDto.setImageUrls(images.stream().map(PostImage::getImageUrl).toList());

        // 组装点赞状态
        Long userId = null;
        try { userId = SecurityUtils.getCurrentUserId(); } catch (Exception ignored) {}
        if (userId != null) {
            postDto.setIsLiked(likeMapper.countByUserIdAndPostId(userId, postId) > 0);
        } else {
            postDto.setIsLiked(false);
        }

        // 浏览量 +1
        postMapper.incrementPostViewCount(postId);

        return postDto;
    }

    /**
     * 编辑帖子（仅限本人）
     */
    public void updatePost(Long postId, PostUpdateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Post post = postMapper.selectByPrimaryKey(postId);

        if (post == null) throw new BusinessException(404, "帖子不存在");
        if (!post.getUserId().equals(userId)) throw new BusinessException(403, "无权编辑他人的帖子");

        Post update = new Post();
        update.setId(postId);
        if (request.getTitle() != null) update.setTitle(request.getTitle());
        if (request.getContent() != null) update.setContent(request.getContent());

        postMapper.updateByPrimaryKeySelective(update);
    }

}
