package com.webstudio.web_studio_app.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element; 
import org.jsoup.select.Elements; 
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FileStorageService {

    private final Path uploadPath;
    private final String uploadsDir = "uploads";

    public FileStorageService() {
        Path staticPath = Paths.get("src/main/resources/static").toAbsolutePath().normalize();
        this.uploadPath = staticPath.resolve(this.uploadsDir).normalize();
        log.info("Путь для загрузки файлов: {}", this.uploadPath.toString());
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            log.error("Не удалось создать директорию для загрузки файлов: {}", uploadPath, e);
            throw new RuntimeException("Не удалось инициализировать директорию для загрузки файлов", e);
        }
    }

    public String saveFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            log.warn("Попытка сохранить пустой или null файл.");
            return null;
        }

        try {
            String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "unnamed_file";
            String extension = "";
            int dotIndex = originalFilename.lastIndexOf(".");
            if (dotIndex > 0) {
                extension = originalFilename.substring(dotIndex);
            }
            String filename = UUID.randomUUID().toString() + extension;
            
            Path targetLocation = uploadPath.resolve(filename);
            file.transferTo(targetLocation.toFile());

            String webPath = "/" + this.uploadsDir + "/" + filename;
            log.info("Файл '{}' успешно сохранен как '{}', веб-путь: '{}'", originalFilename, targetLocation, webPath);
            return webPath;
        } catch (IOException e) {
            log.error("Не удалось сохранить файл: " + file.getOriginalFilename(), e);
            throw new RuntimeException("Не удалось сохранить файл: " + file.getOriginalFilename(), e);
        }
    }

    public void deleteFile(String webPath) {
        if (webPath == null || webPath.isEmpty()) {
            log.warn("Попытка удалить файл с пустым или null веб-путем.");
            return;
        }

        try {
            String relativePathToFile = webPath.startsWith("/") ? webPath.substring(1) : webPath;
            Path staticPathRoot = Paths.get("src/main/resources/static").toAbsolutePath().normalize();
            Path filePath = staticPathRoot.resolve(relativePathToFile).normalize();

            if (!filePath.startsWith(this.uploadPath)) {
                log.warn("Попытка удалить файл вне директории загрузок: {}. Ожидалось в: {}", filePath, this.uploadPath);
                return;
            }

            if (Files.exists(filePath) && Files.isRegularFile(filePath)) {
                Files.delete(filePath);
                log.info("Файл успешно удален: {}", filePath);
            } else {
                log.warn("Файл для удаления не найден или не является файлом: {}", filePath);
            }
        } catch (IOException e) {
            log.error("Ошибка при удалении файла: " + webPath, e);
        }
    }

    public Set<String> extractImageUrlsFromHtml(String htmlContent) {
        Set<String> imageUrls = new HashSet<>();
        if (htmlContent == null || htmlContent.isEmpty()) {
            return imageUrls;
        }

        Document doc = Jsoup.parse(htmlContent);
        Elements images = doc.select("img[src]");

        for (Element image : images) {
            String imageUrl = image.attr("src");
            if (imageUrl != null && imageUrl.startsWith("/" + this.uploadsDir + "/")) {
                imageUrls.add(imageUrl);
            }
        }
        return imageUrls;
    }

    public void deleteFilesByUrls(Set<String> fileUrls) {
        if (fileUrls == null || fileUrls.isEmpty()) {
            return;
        }
        for (String url : fileUrls) {
            deleteFile(url);
        }
    }
}