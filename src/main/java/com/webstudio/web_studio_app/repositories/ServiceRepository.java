package com.webstudio.web_studio_app.repositories;
import com.webstudio.web_studio_app.entities.Service;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ServiceRepository extends JpaRepository<Service, Long>{
    @Query("SELECT s FROM Service s")
    List<Service> findAllOrderByName();
    
    @Query("SELECT s FROM Service s WHERE s.id = :id")
    Service findServiceById(Long id);

}
