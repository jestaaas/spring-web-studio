package com.webstudio.web_studio_app.controllers;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/admin")
public class ImageUploadController {

    @Value("${app.upload.dir:${user.dir}/src/main/resources/static/uploads/}")
    private String uploadDir;
    
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ImageUploadController.class);

    @PostMapping("/upload-image")
    @ResponseBody
    public ResponseEntity<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, String> response = new HashMap<>();
        
        if (file.isEmpty()) {
            response.put("error", "Файл пуст");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            // Получаем оригинальное имя файла и расширение
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String newFilename = UUID.randomUUID().toString() + extension;
            
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("Создана директория для загрузки: {}", uploadPath);
            }
            
            Path filePath = uploadPath.resolve(newFilename);
            
            Files.copy(file.getInputStream(), filePath);
            log.info("Файл сохранен: {}", filePath);
            
            File savedFile = filePath.toFile();
            if (savedFile.exists()) {
                log.info("Проверка файла: файл существует, размер: {} байт", savedFile.length());
            } else {
                log.warn("Проверка файла: файл НЕ существует!");
            }
            
            String fileUrl = "/uploads/" + newFilename;
            
            response.put("location", fileUrl);
            log.info("Файл загружен успешно, доступен по URL: {}", fileUrl);
            
            return ResponseEntity.ok(response);
            
        } catch (IOException e) {
            log.error("Ошибка при загрузке файла", e);
            response.put("error", "Ошибка загрузки файла: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @RequestMapping("/test-uploads")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testUploads() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Path uploadPath = Paths.get(uploadDir);
            boolean directoryExists = Files.exists(uploadPath);
            
            response.put("directoryExists", directoryExists);
            response.put("directoryPath", uploadPath.toString());
            
            if (directoryExists) {
                File dir = uploadPath.toFile();
                File[] files = dir.listFiles();
                
                if (files != null) {
                    response.put("fileCount", files.length);
                    
                    List<Map<String, Object>> fileList = new ArrayList<>();
                    for (File file : files) {
                        Map<String, Object> fileInfo = new HashMap<>();
                        fileInfo.put("name", file.getName());
                        fileInfo.put("size", file.length());
                        fileInfo.put("lastModified", new Date(file.lastModified()));
                        fileList.add(fileInfo);
                    }
                    
                    response.put("files", fileList);
                } else {
                    response.put("fileCount", 0);
                    response.put("error", "Не удалось получить список файлов");
                }
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}