package com.recipe.recipe_backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipe.recipe_backend.dto.LoginRequest;
import com.recipe.recipe_backend.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户认证流程集成测试
 */
@ActiveProfiles("default")

@SpringBootTest // 启动 Spring 上下文，加载所有 Bean
@AutoConfigureMockMvc // 自动配置 MockMvc，用于模拟 HTTP 请求
@Transactional // 关键！测试结束后自动回滚数据库事务，保证数据库干净，测试可重复运行
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper; // 用于将 Java 对象转换为 JSON 字符串

    @Test
    void testRegisterAndLoginFlow() throws Exception {
        // ==========================================
        // 第一步：测试注册接口
        // ==========================================

        // 1. 准备注册数据
        // 这里使用一个唯一的测试用户名，虽然有 @Transactional 回滚，但为了保险起见
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("junit_user");
        registerRequest.setEmail("junit@example.com");
        registerRequest.setPassword("password123");

        // 2. 发送 POST 请求到 /api/auth/register
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest))) // 将对象转为 JSON
                .andDo(print()) // 在控制台打印请求和响应详情，方便调试
                .andExpect(status().isOk()); // 期望状态码是 200

        // ==========================================
        // 第二步：测试登录接口 (使用刚刚注册的账号)
        // ==========================================

        // 1. 准备登录数据
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("junit_user");
        loginRequest.setPassword("password123");

        // 2. 发送 POST 请求到 /api/auth/login
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andDo(print())
                .andExpect(status().isOk()) // 期望状态码是 200
                .andExpect(jsonPath("$.token").exists()) // 关键：期望响应 JSON 中包含 "token" 字段
                .andExpect(jsonPath("$.token").isNotEmpty()); // 期望 token 不为空
    }

    @Test
    void testLoginWithWrongPassword() throws Exception {
        // 测试一个失败的场景：错误的密码
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("junit_user"); // 假设这个用户不存在或密码错误
        loginRequest.setPassword("wrong_password");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andDo(print())
                .andExpect(status().isForbidden()); // 或者 isUnauthorized()，取决于你的异常处理配置
        // 如果你没有配置全局异常处理返回 401/403，默认可能会返回 403 Forbidden
    }
}