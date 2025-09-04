package com.webstudio.web_studio_app.dtos;

import java.util.HashSet; // Import HashSet
import java.util.List;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EditProjectDTO {
    @NotNull(message = "ID проекта не может быть пустым.")
    private Long id;

    @NotBlank(message = "Название проекта не может быть пустым.")
    @Size(max = 255, message = "Название проекта не может превышать 255 символов.")
    private String name;

    @NotBlank(message = "Описание проекта не может быть пустым.")
    private String content;

    @NotNull(message = "Необходимо выбрать отрасль.")
    private Long industryId;

    @Size(min = 1, message = "Выберите хотя бы одну услугу.")
    private Set<Long> serviceIds = new HashSet<>(); 

    private MultipartFile newThumbnailFile;
    private String currentThumbnailPath;

    private String industryName;
    private List<String> serviceNames;
}