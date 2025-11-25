package com.recipe.recipe_backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.recipe.recipe_backend.mapper")
public class RecipeBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecipeBackendApplication.class, args);
    }

}
