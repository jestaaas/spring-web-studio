package com.webstudio.web_studio_app.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectCardDTO {
    private Long id;
    private String name;
    private String thumbnail;
    private List<String> services;
}