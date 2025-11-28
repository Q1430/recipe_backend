package com.recipe.recipe_backend.service;

import com.recipe.recipe_backend.entity.UserPantry;
import com.recipe.recipe_backend.mapper.UserPantryMapper;
import com.recipe.recipe_backend.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PantryService {

    private final UserPantryMapper userPantryMapper;

    //获取我的冰箱列表
    public List<UserPantry> selectByUserId() {
        Long
        if (SecurityUtils.getCurrentUser().getId()) {
            //TODO("getId可能为空，后面再处理")
            return userPantryMapper.selectByUserId(userId);
        }else {
            return userPantryMapper.selectByUserId(userId);
        }
    }
    //添加食材到冰箱,先返回boolean,不过好像不用返回
    public Boolean addToPantry(Long ingredientId, String quantity, Date expiration) {
        Long userId = SecurityUtils.getCurrentUser().getId();
        //TODO("getId可能为空，后面再处理")
        UserPantry userPantry = new UserPantry();
        userPantry.setUserId(userId);
        if(ingredientId==null || quantity==null){
            return false;
        } else if (userPantryMapper.selectAllIngredientIdByUserId(userId).contains(ingredientId)) {
            //TODO("需要考虑是新增还是更新数量 这里先做个简单的逻辑，后续再改")
            userPantry.setIngredientId(ingredientId);
            userPantry.setQuantity(userPantry.getQuantity()+quantity);
            userPantryMapper.insert(userPantry);//忘写update了，后面再写
            return  true;
        } else {
            userPantry.setIngredientId(ingredientId);
            userPantry.setQuantity(quantity);
            userPantry.setExpireDate(expiration);
            return userPantryMapper.insert(userPantry)>0;
        }
    }

    public Boolean deleteFromPantry(Long ingredientId) {
        Long userId = SecurityUtils.getCurrentUser().getId();
        if(ingredientId==null || userId==null){
            return false;
        }else if (userPantryMapper.selectAllIngredientIdByUserId(userId).contains(ingredientId)) {
            return userPantryMapper.deleteByPrimaryKey(ingredientId)>0;
        }else {
            return false;
        }
    }
}
