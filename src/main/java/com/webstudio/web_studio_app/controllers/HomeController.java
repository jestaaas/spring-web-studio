package com.webstudio.web_studio_app.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.webstudio.web_studio_app.dtos.ProjectCardDTO;
import com.webstudio.web_studio_app.dtos.ServiceShortDTO;
import com.webstudio.web_studio_app.services.ProjectService;
import com.webstudio.web_studio_app.services.ServiceService;

import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class HomeController {
    private final ServiceService serviceService;
    private final ProjectService projectService;

    @GetMapping("/")
    public String home(Model model) {
        List<ServiceShortDTO> services = serviceService.getAllServicesShort();
        List<ProjectCardDTO> projects = projectService.getAllProjectCards().stream().limit(12).toList();

        model.addAttribute("services", services);
        model.addAttribute("projects", projects);

        return "index";
    }

}
