package com.recipe.recipe_backend.controller;

import com.recipe.recipe_backend.dto.UpdateProfileRequest;
import com.recipe.recipe_backend.dto.UserProfileDto;
import com.recipe.recipe_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取当前登录用户的个人信息
     */
    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> getMyProfile() {
        // 从 Spring Security 上下文中获取当前经过 JWT 认证的用户名
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        UserProfileDto profile = userService.getMyProfile(currentUsername);
        return ResponseEntity.ok(profile);
    }

    /**
     * 修改个人资料
     */
    @PutMapping("/profile")
    public ResponseEntity<String> updateProfile(@RequestBody UpdateProfileRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        userService.updateProfile(currentUsername, request);
        return ResponseEntity.ok("资料更新成功");
    }
}