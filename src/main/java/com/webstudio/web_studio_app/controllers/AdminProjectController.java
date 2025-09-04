package com.webstudio.web_studio_app.controllers;

import com.webstudio.web_studio_app.dtos.AddProjectDTO;
import com.webstudio.web_studio_app.dtos.EditProjectDTO;
import com.webstudio.web_studio_app.services.IndustryService;
import com.webstudio.web_studio_app.services.ProjectService;
import com.webstudio.web_studio_app.services.ServiceService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid; // Добавлено
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult; // Добавлено
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/projects") // Базовый путь для всех проектов в админке
@RequiredArgsConstructor
public class AdminProjectController {

    private final ProjectService projectService;
    private final IndustryService industryService;
    private final ServiceService serviceService;

    // Страница со списком проектов (индексная страница)
    @GetMapping("")
    public String listProjects(Model model) {
        model.addAttribute("projects", projectService.getAllProjectsForAdmin());
        return "admin/projects/index"; // Путь к шаблону: templates/admin/projects/index.html
    }

    // Отображение формы добавления нового проекта
    @GetMapping("/add")
    public String showAddProjectForm(Model model) {
        model.addAttribute("dto", new AddProjectDTO());
        model.addAttribute("industries", industryService.getAllRawIndustries());
        model.addAttribute("services", serviceService.getAllServices());
        return "admin/projects/add"; // Путь к шаблону: templates/admin/projects/add.html
    }

    // Обработка данных формы добавления нового проекта
    @PostMapping("/add")
    public String addProject(@ModelAttribute("dto") @Valid AddProjectDTO dto, // Добавлено @Valid
                             BindingResult bindingResult, // Добавлено BindingResult
                             RedirectAttributes redirectAttributes,
                             Model model) {

        // Проверяем наличие ошибок валидации
        if (bindingResult.hasErrors()) {
            // Если есть ошибки, добавляем их в модель и возвращаемся на форму
            model.addAttribute("industries", industryService.getAllRawIndustries());
            model.addAttribute("services", serviceService.getAllServices());
            // bindingResult автоматически добавляет ошибки в модель, поэтому errorMessage уже будет доступен
            return "admin/projects/add"; // Возврат на форму добавления с ошибками
        }

        // Проверка файла обложки вручную, так как MultipartFile не всегда корректно обрабатывается @NotNull для пустых файлов
        if (dto.getThumbnail() == null || dto.getThumbnail().isEmpty()) {
            model.addAttribute("errorMessage", "Обложка проекта обязательна.");
            model.addAttribute("industries", industryService.getAllRawIndustries());
            model.addAttribute("services", serviceService.getAllServices());
            return "admin/projects/add";
        }


        try {
            projectService.addProject(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Проект успешно добавлен!");
            return "redirect:/admin/projects"; // Редирект на список проектов (изменено index на общий путь)
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", "Ошибка добавления проекта: " + e.getMessage());
            model.addAttribute("industries", industryService.getAllRawIndustries());
            model.addAttribute("services", serviceService.getAllServices());
            return "admin/projects/add";
        }
    }

    // Отображение формы редактирования проекта
    @GetMapping("/edit/{id}")
    public String showEditProjectForm(@PathVariable("id") Long id, Model model) {
        EditProjectDTO projectDto = projectService.getProjectForEdit(id); // Получите DTO для редактирования
        model.addAttribute("projectDto", projectDto);
        model.addAttribute("allIndustries", industryService.getAllRawIndustries());
        model.addAttribute("allServices", serviceService.getAllServices()); // Передайте все услуги для чекбоксов
        return "admin/projects/edit"; // Путь к шаблону: templates/admin/projects/edit.html
    }

    // Метод для обработки отправки формы редактирования
    @PostMapping("/edit/{id}")
    public String editProject(@PathVariable("id") Long id,
                              @Valid @ModelAttribute("projectDto") EditProjectDTO projectDto,
                              BindingResult result,
                              Model model) {

        // Важно: установить ID из PathVariable, так как он может не быть связан напрямую через Hidden Field
        // или если вам нужно убедиться, что ID соответствует редактируемому проекту
        projectDto.setId(id);

        if (result.hasErrors()) {
            // Если есть ошибки валидации, возвращаемся на ту же страницу
            // и передаем все необходимые данные для отображения формы
            model.addAttribute("allIndustries", industryService.getAllRawIndustries());
            model.addAttribute("allServices", serviceService.getAllServices());
            return "admin/projects/edit"; // Возвращаемся к форме редактирования
        }

        // Если ошибок нет, сохраняем изменения
        projectService.updateProject(projectDto);

        // Перенаправляем на страницу со списком проектов
        return "redirect:/admin/projects";
    }


    // Удаление проекта
    @PostMapping("/delete/{id}")
    public String deleteProject(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            projectService.deleteProject(id);
            redirectAttributes.addFlashAttribute("successMessage", "Проект успешно удален.");
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Не удалось найти проект для удаления с ID: " + id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении проекта: " + e.getMessage());
        }
        return "redirect:/admin/projects"; // Редирект на список проектов
    }
}