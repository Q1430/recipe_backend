package com.recipe.recipe_backend.dto;

import lombok.Data;

import java.util.Date;

@Data
public class PantryDto {
    private Long id;

    private String quantity;

    private Date expireDate;

    //Ingredient表的连表查询结果

    private String ingredientName;

    private String ingredientImage;

    private String ingredientCategory;
}
