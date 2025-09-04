package com.webstudio.web_studio_app.repositories;

import com.webstudio.web_studio_app.entities.Industry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface IndustryRepository extends JpaRepository<Industry, Long> {

    @Query("SELECT i FROM Industry i ORDER BY i.name ASC")
    List<Industry> findAllOrderByName();
}