package com.webstudio.web_studio_app.repositories;

import com.webstudio.web_studio_app.entities.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ApplicationStatusRepository extends JpaRepository<ApplicationStatus, Long> {
    Optional<ApplicationStatus> findByName(String name);
}