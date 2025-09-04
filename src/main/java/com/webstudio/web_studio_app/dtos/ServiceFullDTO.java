package com.webstudio.web_studio_app.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceFullDTO {
    private Long id;

    @NotBlank(message = "Название услуги не может быть пустым.")
    @Size(max = 255, message = "Название услуги не может превышать 255 символов.")
    private String name;

    @NotBlank(message = "Полное описание услуги не может быть пустым.")
    private String content;

    @NotBlank(message = "Краткое описание услуги не может быть пустым.")
    @Size(max = 500, message = "Краткое описание услуги не может превышать 500 символов.")
    private String shortDescription;
}