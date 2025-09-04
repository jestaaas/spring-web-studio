package com.webstudio.web_studio_app.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.webstudio.web_studio_app.entities.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    Page<Project> findByIndustryId(Long industryId, Pageable pageable);
}