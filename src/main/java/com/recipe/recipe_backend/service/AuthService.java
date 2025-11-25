package com.recipe.recipe_backend.service;

import com.recipe.recipe_backend.dto.AuthResponse;
import com.recipe.recipe_backend.dto.LoginRequest;
import com.recipe.recipe_backend.dto.RegisterRequest;
import com.recipe.recipe_backend.entity.User;
import com.recipe.recipe_backend.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor//Lombok自动生成构造函数注入
public class AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    public AuthResponse register(RegisterRequest registerRequest) {

        //检查用户名是否存在
        if (userMapper.selectByUsername(registerRequest.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole("USER");
        //存入数据库
        userMapper.insert(user);
        //生成token返回
        String token = jwtService.generateToken(user);
        return new AuthResponse(token);
    }

    public AuthResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        //认证通过后，查找用户
        User user = userMapper.selectByUsername(loginRequest.getUsername());
        //生成token
        String token = jwtService.generateToken(user);
        return new AuthResponse(token);
    }
}
