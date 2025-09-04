package com.webstudio.web_studio_app.controllers;

import com.webstudio.web_studio_app.entities.Application;
import com.webstudio.web_studio_app.entities.ApplicationStatus;
import com.webstudio.web_studio_app.services.AdminApplicationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/applications") // Базовый путь для этого контроллера
@RequiredArgsConstructor
public class AdminApplicationController {

    private static final Logger logger = LoggerFactory.getLogger(AdminApplicationController.class);
    private final AdminApplicationService adminApplicationService;

    @GetMapping
    public String listAllApplications(Model model) {
        try {
            List<Application> applications = adminApplicationService.getAllApplicationsWithDetails();
            List<ApplicationStatus> allStatuses = adminApplicationService.getAllApplicationStatuses();
            
            model.addAttribute("applications", applications);
            model.addAttribute("allStatuses", allStatuses); // Для выпадающих списков в каждой строке
        } catch (Exception e) {
            logger.error("Ошибка при загрузке списка заявок для администратора", e);
            model.addAttribute("errorMessage", "Не удалось загрузить список заявок.");
        }
        return "admin/applications/index"; // Путь к Thymeleaf шаблону
    }

    @PostMapping("/update-status")
    public String updateApplicationStatus(@RequestParam("applicationId") Long applicationId,
                                          @RequestParam("newStatusId") Long newStatusId,
                                          RedirectAttributes redirectAttributes) {
        try {
            adminApplicationService.updateApplicationStatus(applicationId, newStatusId);
            redirectAttributes.addFlashAttribute("successMessage", "Статус заявки (ID: " + applicationId + ") успешно обновлен.");
        } catch (Exception e) {
            logger.error("Ошибка при обновлении статуса заявки ID: " + applicationId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка обновления статуса: " + e.getMessage());
        }
        return "redirect:/admin/applications"; // Перенаправление обратно на список заявок
    }
}