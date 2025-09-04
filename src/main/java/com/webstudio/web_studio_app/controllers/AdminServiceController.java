package com.webstudio.web_studio_app.controllers;

import com.webstudio.web_studio_app.dtos.ServiceFullDTO;
import com.webstudio.web_studio_app.dtos.ServiceShortDTO;
import com.webstudio.web_studio_app.services.ServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;

import java.util.List;

@Controller
@RequestMapping("/admin/services")
@RequiredArgsConstructor
public class AdminServiceController {

    private final ServiceService serviceService;

    @GetMapping
    public String getAllServices(Model model) {
        List<ServiceShortDTO> services = serviceService.getAllServicesShort();
        model.addAttribute("services", services);
        return "admin/services/index";
    }

    @GetMapping("/add")
    public String showAddServiceForm(Model model) {
        model.addAttribute("serviceDTO", new ServiceFullDTO());
        return "admin/services/add";
    }

    @PostMapping("/add")
    public String addService(@Valid @ModelAttribute("serviceDTO") ServiceFullDTO serviceFullDTO,
                             BindingResult result,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        if (result.hasErrors()) {
            return "admin/services/add";
        }

        try {
            serviceService.saveService(serviceFullDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Услуга успешно добавлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при добавлении услуги: " + e.getMessage());
        }
        return "redirect:/admin/services";
    }

    @GetMapping("/edit/{id}")
    public String showEditServiceForm(@PathVariable Long id, Model model) {
        try {
            ServiceFullDTO serviceFullDTO = serviceService.getServiceFullById(id);
            model.addAttribute("serviceDTO", serviceFullDTO);
            return "admin/services/edit";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Услуга не найдена: " + e.getMessage());
            return "redirect:/admin/services";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateService(@PathVariable Long id,
                                 @Valid @ModelAttribute("serviceDTO") ServiceFullDTO serviceFullDTO,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        serviceFullDTO.setId(id); // Важно установить ID

        if (result.hasErrors()) {
            // Если есть ошибки валидации, возвращаемся на форму 'admin/services/edit'
            // Spring автоматически добавит объект 'serviceDTO' с ошибками в модель
            return "admin/services/edit";
        }

        try {
            serviceService.updateService(serviceFullDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Услуга успешно обновлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при обновлении услуги: " + e.getMessage());
        }
        return "redirect:/admin/services";
    }

    @GetMapping("/delete/{id}")
    public String deleteService(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            serviceService.deleteService(id);
            redirectAttributes.addFlashAttribute("successMessage", "Услуга успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении услуги: " + e.getMessage());
        }
        return "redirect:/admin/services";
    }
}