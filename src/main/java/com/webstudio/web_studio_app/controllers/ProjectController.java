// com/webstudio/web_studio_app/controllers/ProjectController.java
package com.webstudio.web_studio_app.controllers;

import java.util.Collections;
import java.util.Set;

import com.webstudio.web_studio_app.dtos.ProjectCardDTO;
import com.webstudio.web_studio_app.entities.Project;
import com.webstudio.web_studio_app.repositories.IndustryRepository;
import com.webstudio.web_studio_app.repositories.ServiceRepository;
import com.webstudio.web_studio_app.services.ProjectService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final ServiceRepository serviceRepository;
    private final IndustryRepository industryRepository;

    @GetMapping("/projects")
    public String getProjects(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            @RequestParam(required = false) Set<Long> services,
            @RequestParam(required = false) Long industry,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);

        model.addAttribute("allServices", serviceRepository.findAll());
        model.addAttribute("allIndustries", industryRepository.findAll());
        model.addAttribute("selectedServices", services != null ? services : Collections.emptySet());
        model.addAttribute("selectedIndustry", industry);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);

        Page<ProjectCardDTO> projectsPage = projectService.getFilteredProjectCards(
                services != null ? services : Collections.emptySet(),
                industry,
                pageable
        );

        model.addAttribute("projectsPage", projectsPage);
        model.addAttribute("projects", projectsPage.getContent()); // Совместимость с предыдущим кодом, если projects используется напрямую

        return "projects";
    }

    @GetMapping("/projects/{id}")
    public String getProjectDetails(@PathVariable Long id, Model model) {
        Project project = projectService.getProjectById(id);
        model.addAttribute("project", project);
        return "project-details";
    }
}