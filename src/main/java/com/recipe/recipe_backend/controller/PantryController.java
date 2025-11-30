package com.recipe.recipe_backend.controller;

import com.recipe.recipe_backend.dto.PantryDto;
import com.recipe.recipe_backend.service.PantryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pantry")
@RequiredArgsConstructor
public class PantryController {
    private final PantryService pantryService;

    @GetMapping
    public ResponseEntity<List<PantryDto>> getMyPantry(){
        return ResponseEntity.ok(pantryService.selectByUserId());
    }

    @PostMapping
    public ResponseEntity<?> insertPantry(
            @RequestParam Long ingredientId,
            @RequestParam String quantity,
            @RequestParam (required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date expiration
            ){
        boolean success = pantryService.addToPantry(ingredientId, quantity, expiration);
        return  ResponseEntity.ok(Map.of("success", success));
    }

    @DeleteMapping("/{ingredientId}")
    public ResponseEntity<?> deletePantry(@PathVariable("ingredientId") Long ingredientId){
        boolean success = pantryService.deleteFromPantry(ingredientId);
        return  ResponseEntity.ok(Map.of("success", success));
    }
}
