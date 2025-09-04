package com.webstudio.web_studio_app.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class ApplicationFormDTO {

    @NotEmpty(message = "Содержание заявки не может быть пустым.")
    @Size(max = 5000, message = "Содержание заявки не должно превышать 5000 символов.")
    private String content;

    private MultipartFile attachedFile;

    @NotEmpty(message = "Выберите хотя бы одну услугу.")
    private List<Long> selectedServiceIds;
}