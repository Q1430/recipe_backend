package com.recipe.recipe_backend.controller;


import com.recipe.recipe_backend.dto.RecipeDto;
import com.recipe.recipe_backend.service.FileStorageService;
import com.recipe.recipe_backend.service.RecipeService;
import com.recipe.recipe_backend.utils.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {
    private final FileStorageService fileStorageService;

    /**
     * 上传图片接口
     * POST /api/files/upload
     */

    @PostMapping(value = "/upload",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        //增加简单上传文件校验
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.matches(".*\\.(jpg|jpeg|png|webp)$")) {
            throw new BusinessException(400, "只支持上传图片文件");
        }
        if (file.getSize() > 100 * 1024 * 1024) { // 10MB
            throw new BusinessException(400, "文件大小不能超过100MB");
        }

        String fileName = fileStorageService.uploadFile(file);
        return ResponseEntity.ok().body(fileName);
    }
}
