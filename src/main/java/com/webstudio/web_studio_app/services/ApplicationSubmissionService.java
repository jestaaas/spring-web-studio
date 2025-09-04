// com/webstudio/web_studio_app/services/ApplicationSubmissionService.java
package com.webstudio.web_studio_app.services;

import com.webstudio.web_studio_app.config.DataInitializer;
import com.webstudio.web_studio_app.dtos.ApplicationFormDTO;
import com.webstudio.web_studio_app.entities.*;
import com.webstudio.web_studio_app.repositories.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ApplicationSubmissionService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;
    private final ApplicationStatusRepository applicationStatusRepository;
    private final FileStorageService fileStorageService;

    public ApplicationSubmissionService(ApplicationRepository applicationRepository,
                                        UserRepository userRepository,
                                        ServiceRepository serviceRepository,
                                        ApplicationStatusRepository applicationStatusRepository,
                                        FileStorageService fileStorageService) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.applicationStatusRepository = applicationStatusRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public Application createApplication(ApplicationFormDTO dto, String userEmail) {
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + userEmail));

        ApplicationStatus initialStatus = applicationStatusRepository.findByName(DataInitializer.DEFAULT_APPLICATION_STATUS)
                .orElseThrow(() -> new RuntimeException("Начальный статус заявки '" + DataInitializer.DEFAULT_APPLICATION_STATUS + "' не найден."));

        Application application = new Application();
        application.setUser(currentUser);
        application.setStatus(initialStatus);
        application.setContent(dto.getContent());

        MultipartFile attachedFile = dto.getAttachedFile();
        if (attachedFile != null && !attachedFile.isEmpty()) {
            String webPathToFile = fileStorageService.saveFile(attachedFile);
            application.setAttachedFile(webPathToFile);
        }

        Set<ApplicationService> applicationServices = new HashSet<>();
        if (dto.getSelectedServiceIds() != null) {
            for (Long serviceId : dto.getSelectedServiceIds()) {
                com.webstudio.web_studio_app.entities.Service selectedService = serviceRepository.findById(serviceId)
                        .orElseThrow(() -> new RuntimeException("Услуга с ID " + serviceId + " не найдена."));
                
                ApplicationService appServiceLink = new ApplicationService();
                appServiceLink.setApplication(application);
                appServiceLink.setService(selectedService);
                applicationServices.add(appServiceLink);
            }
        }
        application.setApplicationServices(applicationServices);

        return applicationRepository.save(application);
    }

    public List<Application> findApplicationsByUserEmail(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с email " + userEmail + " не найден при поиске заявок."));
        return applicationRepository.findByUserWithStatusOrderByCreationDateDesc(user);
    }
}