package com.webstudio.web_studio_app.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceShortDTO {
    private Long id;
    private String name;
    private String shortDescription;
}
