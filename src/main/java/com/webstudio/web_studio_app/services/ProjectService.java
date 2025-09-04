package com.webstudio.web_studio_app.services;

import com.webstudio.web_studio_app.dtos.AddProjectDTO;
import com.webstudio.web_studio_app.dtos.EditProjectDTO;
import com.webstudio.web_studio_app.dtos.ProjectAdminDTO;
import com.webstudio.web_studio_app.dtos.ProjectCardDTO;
import com.webstudio.web_studio_app.entities.Industry;
import com.webstudio.web_studio_app.entities.Project;
import com.webstudio.web_studio_app.entities.Service;
import com.webstudio.web_studio_app.entities.ServiceProject;
import com.webstudio.web_studio_app.exceptions.ResourceNotFoundException;
import com.webstudio.web_studio_app.repositories.IndustryRepository;
import com.webstudio.web_studio_app.repositories.ProjectRepository;
import com.webstudio.web_studio_app.repositories.ServiceRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page; 
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable; 
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List; 
import java.util.Set;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final IndustryRepository industryRepository;
    private final ServiceRepository serviceRepository;
    private final FileStorageService fileStorageService;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Проект", "ID", id));
    }

    public void addProject(AddProjectDTO dto) {
        Industry industry = industryRepository.findById(dto.getIndustryId())
                .orElseThrow(() -> new IllegalArgumentException("Отрасль не найдена с ID: " + dto.getIndustryId()));

        String thumbnailPath = null;
        if (dto.getThumbnail() != null && !dto.getThumbnail().isEmpty()) {
            validateImageFile(dto.getThumbnail());
            thumbnailPath = fileStorageService.saveFile(dto.getThumbnail());
        }

        Project project = Project.builder()
                .name(dto.getName())
                .content(dto.getContent())
                .industry(industry)
                .thumbnail(thumbnailPath)
                .serviceProjects(new HashSet<>())
                .build();

        if (dto.getServiceIds() != null && !dto.getServiceIds().isEmpty()) {
            Set<ServiceProject> serviceProjects = dto.getServiceIds().stream()
                    .map(serviceId -> {
                        Service service = serviceRepository.findById(serviceId)
                                .orElseThrow(() -> new IllegalArgumentException("Услуга не найдена с ID: " + serviceId));
                        return ServiceProject.builder()
                                .project(project)
                                .service(service)
                                .build();
                    })
                    .collect(Collectors.toSet());
            project.setServiceProjects(serviceProjects);
        }
        projectRepository.save(project);
    }

    public EditProjectDTO getProjectForEdit(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Проект не найден с ID: " + projectId));

        return EditProjectDTO.builder()
                .id(project.getId())
                .name(project.getName())
                .content(project.getContent())
                .industryId(project.getIndustry().getId())
                .currentThumbnailPath(project.getThumbnail())
                .serviceIds(project.getServiceProjects().stream()
                        .map(sp -> sp.getService().getId())
                        .collect(Collectors.toSet()))
                .build();
    }

    public void updateProject(EditProjectDTO dto) {
        Project project = projectRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Проект для обновления не найден с ID: " + dto.getId()));

        Industry industry = industryRepository.findById(dto.getIndustryId())
                .orElseThrow(() -> new IllegalArgumentException("Отрасль не найдена с ID: " + dto.getIndustryId()));

        String oldContent = project.getContent();
        String oldThumbnailPath = project.getThumbnail();

        project.setName(dto.getName());
        project.setContent(dto.getContent());
        project.setIndustry(industry);

        MultipartFile newThumbnailFile = dto.getNewThumbnailFile();
        if (newThumbnailFile != null && !newThumbnailFile.isEmpty()) {
            validateImageFile(newThumbnailFile);
            if (oldThumbnailPath != null && !oldThumbnailPath.isEmpty()) {
                fileStorageService.deleteFile(oldThumbnailPath);
            }
            String newThumbnailPath = fileStorageService.saveFile(newThumbnailFile);
            project.setThumbnail(newThumbnailPath);
        }

        if (project.getServiceProjects() == null) {
            project.setServiceProjects(new HashSet<>());
        }

        project.getServiceProjects().clear();

        if (dto.getServiceIds() != null && !dto.getServiceIds().isEmpty()) {
            for (Long serviceId : dto.getServiceIds()) {
                Service service = serviceRepository.findById(serviceId)
                        .orElseThrow(() -> new IllegalArgumentException("Услуга не найдена с ID: " + serviceId));

                ServiceProject serviceProject = ServiceProject.builder()
                        .project(project)
                        .service(service)
                        .build();

                project.getServiceProjects().add(serviceProject);
            }
        }

        projectRepository.save(project);

        Set<String> oldImageUrls = fileStorageService.extractImageUrlsFromHtml(oldContent);
        Set<String> newImageUrls = fileStorageService.extractImageUrlsFromHtml(project.getContent());

        Set<String> imagesToDelete = new HashSet<>(oldImageUrls);
        imagesToDelete.removeAll(newImageUrls);

        fileStorageService.deleteFilesByUrls(imagesToDelete);
    }

    public void deleteImagesFromProjectContent(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Проект не найден с ID: " + projectId));

        Set<String> imageUrls = fileStorageService.extractImageUrlsFromHtml(project.getContent());

        fileStorageService.deleteFilesByUrls(imageUrls);
    }

    public void clearProjectContentImages(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Проект не найден с ID: " + projectId));

        Set<String> imageUrls = fileStorageService.extractImageUrlsFromHtml(project.getContent());

        fileStorageService.deleteFilesByUrls(imageUrls);
    }

    public List<ProjectCardDTO> getAllProjectCards() {
        return projectRepository.findAll().stream()
                .map(this::mapToCardDto)
                .collect(Collectors.toList());
    }

    private ProjectCardDTO mapToCardDto(Project project) {
        return ProjectCardDTO.builder()
                .id(project.getId())
                .name(project.getName())
                .thumbnail(project.getThumbnail())
                .services(
                        project.getServiceProjects().stream()
                                .map(sp -> sp.getService().getName())
                                .collect(Collectors.toList())
                )
                .build();
    }

    public List<ProjectAdminDTO> getAllProjectsForAdmin() {
        return projectRepository.findAll().stream()
                .map(project -> ProjectAdminDTO.builder()
                        .id(project.getId())
                        .name(project.getName())
                        .thumbnail(project.getThumbnail())
                        .industryName(project.getIndustry().getName())
                        .serviceNames(
                                project.getServiceProjects().stream()
                                        .map(sp -> sp.getService().getName())
                                        .toList()
                        )
                        .build())
                .toList();
    }

    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Проект не найден с ID: " + id));

        if (project.getThumbnail() != null && !project.getThumbnail().isEmpty()) {
            fileStorageService.deleteFile(project.getThumbnail());
        }

        Set<String> imageUrls = fileStorageService.extractImageUrlsFromHtml(project.getContent());

        fileStorageService.deleteFilesByUrls(imageUrls);

        projectRepository.delete(project);
    }

    public Page<ProjectCardDTO> getFilteredProjectCards(Set<Long> serviceIds, Long industryId, Pageable pageable) {

        List<Project> allProjects = projectRepository.findAll();

        List<Project> filteredProjectsList = allProjects.stream()
                .filter(project -> {
                    boolean industryMatch = industryId == null || project.getIndustry().getId().equals(industryId);
                    boolean servicesMatch = serviceIds == null || serviceIds.isEmpty() ||
                            project.getServiceProjects().stream()
                                    .anyMatch(sp -> serviceIds.contains(sp.getService().getId()));
                    return industryMatch && servicesMatch;
                })
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredProjectsList.size());
        List<ProjectCardDTO> pageContent = filteredProjectsList.subList(start, end).stream()
                .map(this::mapToCardDto)
                .collect(Collectors.toList());

        return new PageImpl<>(pageContent, pageable, filteredProjectsList.size());
    }

    private void validateImageFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Файл не может быть пустым.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Размер файла превышает максимально допустимые 10 МБ.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Разрешены только файлы изображений (JPG, PNG, GIF и т.д.).");
        }
    }
}