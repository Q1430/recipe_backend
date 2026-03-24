package com.recipe.recipe_backend.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.recipe.recipe_backend.dto.RecipeDetailDto;
import com.recipe.recipe_backend.dto.RecipeDto;
import com.recipe.recipe_backend.dto.RecipeIngredientDto;
import com.recipe.recipe_backend.dto.RecipeStepDto;
import com.recipe.recipe_backend.entity.Ingredient;
import com.recipe.recipe_backend.entity.Recipe;
import com.recipe.recipe_backend.entity.RecipeIngredient;
import com.recipe.recipe_backend.entity.RecipeStep;
import com.recipe.recipe_backend.mapper.RecipeIngredientMapper;
import com.recipe.recipe_backend.mapper.RecipeMapper;
import com.recipe.recipe_backend.mapper.RecipeStepMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeMapper recipeMapper;
    private final RecipeStepMapper recipeStepMapper;
    private final RecipeIngredientMapper recipeIngredientMapper;

    // --- 核心：内存缓存变量 ---
    private List<String> cachedCategories = new ArrayList<>();
    private long lastCacheTime = 0;
    // 设置缓存过期时间：比如 12 小时 (以毫秒为单位)
    private static final long CACHE_EXPIRATION = 12 * 60 * 60 * 1000;

    public List<String> getAllCategories() {
        long currentTime = System.currentTimeMillis();

        // 1. 如果缓存里有数据，并且还没过期，直接“秒回”给前端！
        if (!cachedCategories.isEmpty() && (currentTime - lastCacheTime < CACHE_EXPIRATION) ){
            System.out.println("命中内存缓存，直接返回分类列表！"); // 调试用，以后可删
            return cachedCategories;
        }
        // 2. 如果缓存为空，或者已经过期了，才去老老实实查一次数据库
        System.out.println("缓存失效或为空，正在查询数据库...");
        List<String> categoriesFromDb = recipeMapper.getAllCategories();

        // 3. 把查到的最新数据更新到内存里，并刷新一下时间戳
        if (categoriesFromDb != null && !categoriesFromDb.isEmpty()) {
            cachedCategories = categoriesFromDb;
            lastCacheTime = currentTime;
        }
        return cachedCategories;
    }

    public PageInfo<RecipeDto> getRecipesByCategories(List<String> categories, int page, int size) {
        PageHelper.startPage(page, size);

        // 调用 Mapper 里的 IN 查询
        List<Recipe> recipes = recipeMapper.selectByCategories(categories);

        PageInfo<Recipe> pageInfo = new PageInfo<>(recipes);
        List<RecipeDto> dtoList = recipes.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        PageInfo<RecipeDto> dtoPageInfo = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo, dtoPageInfo);
        dtoPageInfo.setList(dtoList);

        return dtoPageInfo;
    }

    /**
     * 随机获取菜谱（分页格式，默认10条）
     * 保持和其他接口统一返回 PageInfo<RecipeDto>
     */
    public PageInfo<RecipeDto> getRandomRecipes(int page, int size) {
        // 开启分页（默认size=10，就是随机10条）
        PageHelper.startPage(page, size);

        // 查询随机数据
        List<Recipe> recipes = recipeMapper.selectRandom();

        // 转 DTO
        List<RecipeDto> dtoList = recipes.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        // 封装成分页对象
        PageInfo<Recipe> pageInfo = new PageInfo<>(recipes);
        PageInfo<RecipeDto> dtoPageInfo = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo, dtoPageInfo);
        dtoPageInfo.setList(dtoList);

        return dtoPageInfo;
    }

    /**
     * 获取热门菜谱（按点赞数+浏览量排序）
     */
    public PageInfo<RecipeDto> getPopularRecipes(int page, int size) {
        PageHelper.startPage(page, size);

        List<Recipe> recipes = recipeMapper.selectPopular();

        List<RecipeDto> dtoList = recipes.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        PageInfo<Recipe> pageInfo = new PageInfo<>(recipes);
        PageInfo<RecipeDto> dtoPageInfo = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo, dtoPageInfo);
        dtoPageInfo.setList(dtoList);

        return dtoPageInfo;
    }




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
        // 每次查看详情，浏览量 +1
        recipeMapper.incrementViewCount(recipeId);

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

    /**
     * 按食材搜索菜谱
     */
    public PageInfo<RecipeDto> searchRecipesByIngredients(List<Long> ingredientIds, int page, int size){
        PageHelper.startPage(page, size);
        List<Recipe> recipes = recipeMapper.searchByIngredientIds(ingredientIds);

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
