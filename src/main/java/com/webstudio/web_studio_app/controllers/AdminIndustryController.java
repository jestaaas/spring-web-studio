package com.webstudio.web_studio_app.controllers;

import com.webstudio.web_studio_app.dtos.IndustryDTO;
import com.webstudio.web_studio_app.services.IndustryService;
import jakarta.validation.Valid; // Импортируем аннотацию Valid
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult; // Импортируем BindingResult
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/industries")
@RequiredArgsConstructor
public class AdminIndustryController {

    private final IndustryService industryService;

    @GetMapping
    public String getAllIndustries(Model model) {
        List<IndustryDTO> industries = industryService.getAllIndustriesForAdmin();
        model.addAttribute("industries", industries);
        return "admin/industries/index";
    }

    @GetMapping("/add")
    public String showAddIndustryForm(Model model) {
        // Убедимся, что в модель добавляется объект IndustryDTO,
        // даже если он пустой, чтобы Thymeleaf мог связать с ним поля формы.
        if (!model.containsAttribute("industry")) {
            model.addAttribute("industry", new IndustryDTO());
        }
        return "admin/industries/add";
    }

    @PostMapping("/add")
    public String addIndustry(@Valid @ModelAttribute("industry") IndustryDTO industryDTO,
                              BindingResult bindingResult, // Добавляем BindingResult
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("industry", industryDTO);
            return "admin/industries/add";
        }
        try {
            industryService.saveIndustry(industryDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Отрасль успешно добавлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при добавлении отрасли: " + e.getMessage());
        }
        return "redirect:/admin/industries";
    }

    @GetMapping("/edit/{id}")
    public String showEditIndustryForm(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("industry")) {
            try {
                IndustryDTO industryDTO = industryService.getIndustryByIdForAdmin(id);
                model.addAttribute("industry", industryDTO);
            } catch (Exception e) {
                model.addAttribute("pageErrorMessage", "Отрасль не найдена с ID: " + id);
                model.addAttribute("industries", industryService.getAllIndustriesForAdmin());
                return "admin/industries/index";
            }
        }
        return "admin/industries/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateIndustry(@PathVariable Long id,
                                 @Valid @ModelAttribute("industry") IndustryDTO industryDTO,
                                 BindingResult bindingResult, // Добавляем BindingResult
                                 RedirectAttributes redirectAttributes,
                                 Model model) { // Добавляем Model для возврата на форму с ошибками
        industryDTO.setId(id); // Устанавливаем ID, так как он не приходит из формы в объекте напрямую в некоторых конфигурациях
        if (bindingResult.hasErrors()) {
            model.addAttribute("industry", industryDTO); // Передаем обратно объект с введенными данными и ошибками
            return "admin/industries/edit"; // Имя шаблона для формы редактирования
        }
        try {
            industryService.updateIndustry(industryDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Отрасль успешно обновлена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при обновлении отрасли: " + e.getMessage());
        }
        return "redirect:/admin/industries";
    }

    @GetMapping("/delete/{id}")
    public String deleteIndustry(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            industryService.deleteIndustry(id);
            redirectAttributes.addFlashAttribute("successMessage", "Отрасль успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении отрасли: " + e.getMessage());
        }
        return "redirect:/admin/industries";
    }
}