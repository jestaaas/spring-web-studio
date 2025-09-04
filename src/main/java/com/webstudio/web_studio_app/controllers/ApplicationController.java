// com/webstudio/web_studio_app/controllers/ApplicationController.java
package com.webstudio.web_studio_app.controllers;

import com.webstudio.web_studio_app.dtos.ApplicationFormDTO;
import com.webstudio.web_studio_app.entities.Application; // Импорт Application
// import com.webstudio.web_studio_app.entities.Service; // Уже есть
import com.webstudio.web_studio_app.repositories.ServiceRepository;
import com.webstudio.web_studio_app.services.ApplicationSubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationSubmissionService applicationSubmissionService;
    private final ServiceRepository serviceRepository; // Если используется в других методах
    
    // Метод для отображения формы создания (остается без изменений)
    @GetMapping("/new")
    public String showCreateApplicationForm(Model model) {
        if (!model.containsAttribute("applicationForm")) {
             model.addAttribute("applicationForm", new ApplicationFormDTO());
        }
        List<com.webstudio.web_studio_app.entities.Service> allServices = serviceRepository.findAllOrderByName();
        model.addAttribute("allServices", allServices);
        return "applications/create_application"; // Имя шаблона для формы создания
    }

    // Метод для обработки формы создания (остается без изменений)
    @PostMapping("/create")
    public String processCreateApplication(@Valid @ModelAttribute("applicationForm") ApplicationFormDTO applicationForm,
                                           BindingResult bindingResult,
                                           Principal principal,
                                           RedirectAttributes redirectAttributes,
                                           Model model) {
        if (principal == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            List<com.webstudio.web_studio_app.entities.Service> allServices = serviceRepository.findAllOrderByName();
            model.addAttribute("allServices", allServices);
            return "applications/create_application";
        }

        try {
            applicationSubmissionService.createApplication(applicationForm, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Ваша заявка успешно создана!");
            return "redirect:/applications"; 
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при создании заявки: " + e.getMessage());
            redirectAttributes.addFlashAttribute("applicationForm", applicationForm); 
            return "redirect:/applications/new";
        }
    }


    /**
     * Отображает список заявок текущего пользователя.
     * Доступен по GET /applications
     */
    @GetMapping // Этот метод уже соответствует GET /applications
    public String listUserApplications(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        String userEmail = principal.getName();
        List<Application> userApplications = applicationSubmissionService.findApplicationsByUserEmail(userEmail);
        
        model.addAttribute("applications", userApplications);
        return "applications/index"; // <-- ИЗМЕНЕНО: новое имя и путь к шаблону
    }
}