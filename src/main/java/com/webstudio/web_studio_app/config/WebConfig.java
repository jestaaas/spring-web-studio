package com.webstudio.web_studio_app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:${user.dir}/src/main/resources/static/uploads/}")
    private String uploadDir;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WebConfig.class);

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Регистрируем путь к загруженным изображениям
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("classpath:/static/uploads/")
                .setCachePeriod(3600); // Кэширование на час
        
        // Для случая если папка находится не в classpath, а в локальной файловой системе
        Path uploadPath = Paths.get(uploadDir);
        String uploadAbsolutePath = uploadPath.toFile().getAbsolutePath();
        
        // Добавляем слэш в конце пути если его нет
        if (!uploadAbsolutePath.endsWith("/")) {
            uploadAbsolutePath += "/";
        }
        
        // Регистрируем дополнительный ResourceHandler для доступа к файлам из внешней директории
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadAbsolutePath);
        
        log.info("Добавлен ResourceHandler для uploads: {}", uploadAbsolutePath);
    }
}