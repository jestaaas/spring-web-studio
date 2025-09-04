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
public class IndustryDTO {
    private Long id;

    @NotBlank(message = "Название отрасли не должно быть пустым")
    @Size(min = 2, max = 100, message = "Название отрасли должно содержать от 2 до 100 символов")
    private String name;
}