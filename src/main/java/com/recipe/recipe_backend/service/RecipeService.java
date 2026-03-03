package com.recipe.recipe_backend.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.RecipeDetailDto;
import com.recipe.recipe_backend.dto.RecipeDto;
import com.recipe.recipe_backend.dto.RecipeIngredientDto;
import com.recipe.recipe_backend.dto.RecipeStepDto;
import com.recipe.recipe_backend.entity.Recipe;
import com.recipe.recipe_backend.entity.RecipeIngredient;
import com.recipe.recipe_backend.entity.RecipeStep;
import com.recipe.recipe_backend.mapper.RecipeIngredientMapper;
import com.recipe.recipe_backend.mapper.RecipeMapper;
import com.recipe.recipe_backend.mapper.RecipeStepMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeMapper recipeMapper;
    private final RecipeStepMapper recipeStepMapper;
    private final RecipeIngredientMapper recipeIngredientMapper;

    //辅助方法
    // 辅助方法：Entity -> DTO
    private RecipeDto convertToDto(Recipe recipe) {
        RecipeDto dto = new RecipeDto();
        BeanUtils.copyProperties(recipe, dto);
        return dto;
    }

    //获取列表(分页)
    public PageInfo<RecipeDto> getRecipeList(int page, int size){
        //开启分页，PageHelper 会自动拦截下一条 SQL 进行分页处理
        PageHelper.startPage(page, size);

        //查询数据库 只查主表，列表页不需要展示详细步骤
        List<Recipe> recipes = recipeMapper.selectAll();

        //获取分页元数据
        PageInfo<Recipe> pageInfo = new PageInfo<>(recipes);

//        //将PageInfo<Recipe>转为PageInfo<RecipeDto>
//        PageInfo<RecipeDto> dtoPageInfo = new PageInfo<>();
//        BeanUtils.copyProperties(recipes, dtoPageInfo);

        //转换列表内容
        List<RecipeDto> dtoList = recipes.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        // 5. 创建目标 PageInfo 对象
        PageInfo<RecipeDto> dtoPageInfo = new PageInfo<>();
        //复制分页属性
        BeanUtils.copyProperties(pageInfo, dtoList);
        dtoPageInfo.setList(dtoList);
        return  dtoPageInfo;
    }

    /**
     * 获取详情(java层组装数据)
     * 采用查询+内存组装，避免多表join产生的笛卡尔积问题
     */
    public RecipeDetailDto getRecipeDetail(Long recipeId){
        //查主表
        Recipe recipe = recipeMapper.selectByPrimaryKey(recipeId);
        if(recipe == null){
            return null;
        }

        //查步骤表
        List<RecipeStep> recipeSteps = recipeStepMapper.selectByRecipeId(recipeId);

        //查配料表
        List<RecipeIngredient> recipeIngredients = recipeIngredientMapper.selectByRecipeId(recipeId);

        //组装DTO
        RecipeDetailDto recipeDetailDto = new RecipeDetailDto();
        //复制主表属性
        BeanUtils.copyProperties(recipe, recipeDetailDto);

        //转换并设置步骤列表
        List<RecipeStepDto> stepDtos = recipeSteps.stream().map(step ->{
            RecipeStepDto recipeStepDto = new RecipeStepDto();
            BeanUtils.copyProperties(step, recipeStepDto);
            return recipeStepDto;
        }).collect(Collectors.toList());
        recipeDetailDto.setSteps(stepDtos);

        //转换并设置步骤列表
        List<RecipeIngredientDto> recipeIngredientDtos = recipeIngredients.stream().map(ingredient ->{
            RecipeIngredientDto recipeIngredientDto = new RecipeIngredientDto();
            BeanUtils.copyProperties(ingredient, recipeIngredientDto);
            return recipeIngredientDto;
        }).collect(Collectors.toList());
        recipeDetailDto.setIngredients(recipeIngredientDtos);

        return recipeDetailDto;
    }

    /**
     * 分页搜索菜谱
     */
    public PageInfo<RecipeDto> searchRecipes(String keyword,int page, int size){
        PageHelper.startPage(page, size);

        List<Recipe> recipes = recipeMapper.searchByKeyword(keyword);

        //转换
        PageInfo<Recipe> recipePageInfo = new PageInfo<>(recipes);
        PageInfo<RecipeDto> recipePageInfoDto = new PageInfo<>();
        BeanUtils.copyProperties(recipePageInfo, recipePageInfoDto);

        List<RecipeDto> dtoList = recipePageInfo.getList().stream()
                .map(this::convertToDto)
                .toList();

        recipePageInfoDto.setList(dtoList);
        return recipePageInfoDto;
    }



}
