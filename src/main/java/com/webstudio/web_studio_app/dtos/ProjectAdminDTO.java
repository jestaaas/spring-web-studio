package com.webstudio.web_studio_app.dtos;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProjectAdminDTO {
    private Long id;
    private String name;
    private String thumbnail;
    private String industryName;
    private List<String> serviceNames;

}
