package com.recipe.recipe_backend.service;

import com.recipe.recipe_backend.dto.PantryDto;
import com.recipe.recipe_backend.entity.UserPantry;
import com.recipe.recipe_backend.mapper.UserPantryMapper;
import com.recipe.recipe_backend.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PantryService {

    private static final Logger log = LoggerFactory.getLogger(PantryService.class);
    private final UserPantryMapper userPantryMapper;

    //获取我的冰箱列表
    public List<PantryDto> selectByUserId() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return null;
        }else {
            return userPantryMapper.selectPantryByUserId(userId);
        }
    }
    //查找冰箱里是否有某种食材
    public UserPantry selectByUserIdAndIngredientId(Long ingredientId) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null&&ingredientId==null) {
            return null;
        }else {
            return userPantryMapper.selectByUserIdAndIngredientId(userId,ingredientId);
        }
    }

    @Transactional
    //添加食材到冰箱,先返回boolean,不过好像不用返回
    public Boolean addToPantry(Long ingredientId, String quantity, Date expiration) {
        Long userId = SecurityUtils.getCurrentUserId();
        UserPantry existingItem = userPantryMapper.selectByUserIdAndIngredientId(userId, ingredientId);
        if(ingredientId==null || quantity==null){
            return false;
        } else if (userPantryMapper.selectByUserIdAndIngredientId(userId,ingredientId)!=null) {
            //直接覆盖旧值
            existingItem.setQuantity(quantity);
            if(expiration!=null){
                existingItem.setExpireDate(expiration);
            }
            return userPantryMapper.updateByPrimaryKeySelective(existingItem)>0;
        } else {
            //不存在则新增
            UserPantry newItem = new UserPantry();
            newItem.setUserId(userId);
            newItem.setIngredientId(ingredientId);
            newItem.setQuantity(quantity);
            newItem.setExpireDate(expiration);
            return userPantryMapper.insert(newItem) > 0;
        }
    }

    public Boolean deleteFromPantry(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        UserPantry existingItem = userPantryMapper.selectByUserIdAndPantryId(userId, id);
        log.info("existingItem:{},ingredientId:{},userId:{}",existingItem,id,userId);
        if(id==null || userId==null||existingItem==null){
            return false;
        }else {
            return userPantryMapper.deleteByUserIdAndPantryId(userId, id) > 0;
        }
    }
}
