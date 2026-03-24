package com.recipe.recipe_backend.service;

import com.recipe.recipe_backend.dto.UpdateProfileRequest;
import com.recipe.recipe_backend.dto.UserProfileDto;
import com.recipe.recipe_backend.entity.User;
import com.recipe.recipe_backend.mapper.UserMapper;
import com.recipe.recipe_backend.utils.BusinessException;
import lombok.RequiredArgsConstructor;
import com.recipe.recipe_backend.config.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;


    public UserProfileDto getMyProfile(String username){
//         1. 根据 username 从数据库查询 User 实体
         User user = userMapper.selectByUsername(username);
         if (user == null) throw new RuntimeException("用户不存在");

        // 2. 将实体转换为 DTO 抛给前端 (这里写伪代码，你需要替换成你自己的查询)
        UserProfileDto dto = new UserProfileDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setBio(user.getBio());
        return dto;
    }

    /**
     * 更新用户信息
     * @param username
     * @param request
     */
    public void updateProfile(String username, UpdateProfileRequest request){
        // 1. 查询用户
         User user = userMapper.selectByUsername(username);

        // 2. 更新字段 (只更新前端传过来的非 null 字段)
        if (request.getNickname() != null) user.setNickname(request.getNickname());
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());
        if (request.getBio() != null) user.setBio(request.getBio());
        // 3. 保存回数据库
         userMapper.updateByPrimaryKey(user);
    }

    /**
     * 查询其他用户公开信息
     * @param userId
     * @return
     */
    public UserProfileDto getUserById(Long userId) {
        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null) throw new RuntimeException("用户不存在");

        UserProfileDto dto = new UserProfileDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setBio(user.getBio());
        return dto;

    }

    public void changePassword(String username,String oldPassword, String newPassword){
        User user = userMapper.selectByUsername(username);
        if (user ==null) throw  new BusinessException(404,"用户不存在");

        //验证旧密码是否正确
        if(!passwordEncoder.matches(oldPassword,user.getPasswordHash())){
            throw new BusinessException(400,"旧密码错误");
        }
        //加密新密码并保存
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userMapper.updateByPrimaryKeySelective(user);
    }
}
