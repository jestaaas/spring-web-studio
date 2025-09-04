package com.webstudio.web_studio_app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.webstudio.web_studio_app.services.ServiceService;

import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class ServiceController {
    private final ServiceService serviceService;
    @GetMapping("/services")
    public String servicesPage(Model model) {
        model.addAttribute("services", serviceService.getAllServices());
        return "services";
    }    
}
