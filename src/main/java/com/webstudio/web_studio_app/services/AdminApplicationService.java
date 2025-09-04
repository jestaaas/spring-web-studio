// com/webstudio/web_studio_app/services/AdminApplicationService.java
package com.webstudio.web_studio_app.services;

import com.webstudio.web_studio_app.entities.Application;
import com.webstudio.web_studio_app.entities.ApplicationStatus;
import com.webstudio.web_studio_app.repositories.ApplicationRepository;
import com.webstudio.web_studio_app.repositories.ApplicationStatusRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusRepository applicationStatusRepository;

    public List<Application> getAllApplicationsWithDetails() {
        return applicationRepository.findAllWithUserDetailsAndStatus();
    }

    public List<ApplicationStatus> getAllApplicationStatuses() {
       
        return applicationStatusRepository.findAll(); 
    }

    public void updateApplicationStatus(Long applicationId, Long newStatusId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("Заявка с ID " + applicationId + " не найдена."));

        ApplicationStatus newStatus = applicationStatusRepository.findById(newStatusId)
                .orElseThrow(() -> new EntityNotFoundException("Статус с ID " + newStatusId + " не найден."));

        application.setStatus(newStatus);
        
        applicationRepository.save(application);
    }

}