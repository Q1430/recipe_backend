package com.recipe.recipe_backend.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.RecipeDto;
import com.recipe.recipe_backend.entity.Recipe;
import com.recipe.recipe_backend.entity.UserFavorite;
import com.recipe.recipe_backend.mapper.PostMapper;
import com.recipe.recipe_backend.mapper.RecipeMapper;
import com.recipe.recipe_backend.mapper.UserFavoriteMapper;
import com.recipe.recipe_backend.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final UserFavoriteMapper userFavoriteMapper;
    private final RecipeMapper recipeMapper;

    /**
     * 切换收藏状态
     */
    @Transactional
    public boolean toggleFavorite(Long recipeId) {
        Long userId = SecurityUtils.getCurrentUserId();
        //检查是否已收藏
        Integer count = userFavoriteMapper.countByUserIdAndRecipeId(userId,recipeId);
        //获取食谱当前信息
        Recipe recipe = recipeMapper.selectByPrimaryKey(recipeId);

        if (count > 0) {
            //取消点赞
            userFavoriteMapper.deleteByUserIdAndRecipeId(userId,recipeId);
            //更新点赞数-1
            recipe.setFavoriteCount(Math.max(0, recipe.getFavoriteCount() - 1));
            recipeMapper.updateByPrimaryKeySelective(recipe);
            return false;//返回false表示当前为未收藏
        }else{
            UserFavorite userFavorite = new UserFavorite();
            userFavorite.setUserId(userId);
            userFavorite.setRecipeId(recipeId);
            userFavoriteMapper.insert(userFavorite);
            //更新食谱收藏数+1
            recipe.setFavoriteCount(recipe.getFavoriteCount() + 1);
            recipeMapper.updateByPrimaryKeySelective(recipe);
            return  true;//
        }
    }

    /**
     * 获取我的收藏列表
     */
    public PageInfo<RecipeDto> getMyFavorites(int page, int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        PageHelper.startPage(page, size);

        //调用UserFavoriteMapper中的关联查询
        List<Recipe> recipeList = userFavoriteMapper.selectRecipesByUserId(userId);

        List<RecipeDto> dtoList = recipeList.stream().map(recipe -> {
            RecipeDto recipeDto = new RecipeDto();
            BeanUtils.copyProperties(recipe, recipeDto);
            return recipeDto;
        }).collect(Collectors.toList());

        PageInfo<Recipe> recipePageInfo = new PageInfo<>(recipeList);
        PageInfo<RecipeDto> dtoPageInfo = new PageInfo<>();
        BeanUtils.copyProperties(recipePageInfo, dtoPageInfo);


        dtoPageInfo.setList(dtoList);
        return dtoPageInfo;
    }

    /**
     * 检查单个菜谱是否被当前用户收藏(用于详情页高亮展示)
     */
    public boolean isFavorite(Long recipeId) {
        // 如果用户没登录(SecurityUtils可能会抛异常，或者返回null)，这里要小心处理
        // 假设这个方法只在登录后调用，或者我们在 Controller 层处理未登录情况
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            return userFavoriteMapper.countByUserIdAndRecipeId(userId,recipeId) > 0;
        }catch (Exception e){
            return false;//未登录默认未收藏
        }
    }

}
