package com.webstudio.web_studio_app.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;


@Controller
@RequestMapping("/debug")
public class FileDebugController {

    @Value("${app.upload.dir:${user.dir}/src/main/resources/static/uploads/}")
    private String uploadDir;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FileDebugController.class);

    @GetMapping("/file/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        log.info("Запрос файла: {}", filename);
        
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename);
            File file = filePath.toFile();
            
            if (file.exists() && file.isFile()) {
                log.info("Файл найден: {}, размер: {} байт", filePath, file.length());
                Resource resource = new FileSystemResource(file);
                
                // Определим Content-Type
                String contentType = determineContentType(filename);
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                        .body(resource);
            } else {
                log.warn("Файл не найден: {}", filePath);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("Ошибка при обработке файла", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    private String determineContentType(String filename) {
        filename = filename.toLowerCase();
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (filename.endsWith(".png")) {
            return "image/png";
        } else if (filename.endsWith(".gif")) {
            return "image/gif";
        } else if (filename.endsWith(".svg")) {
            return "image/svg+xml";
        } else if (filename.endsWith(".webp")) {
            return "image/webp";
        } else {
            return "application/octet-stream";
        }
    }
}
