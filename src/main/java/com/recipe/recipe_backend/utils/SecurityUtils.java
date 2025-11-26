package com.recipe.recipe_backend.utils;

import com.recipe.recipe_backend.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

public class SecurityUtils {
    /**
     * 获取当前用户的ID
     * 在JwtAuthFilter中已经将User对象放入Authentication
     */
    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            return ((User)authentication.getPrincipal()).getId();
        }
        throw new RuntimeException("用户未登录或身份无效");
    }
    /**
     * 获取当前登录对象
     */
    public static User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            return (User)authentication.getPrincipal();
        }
        return null;
    }
}
