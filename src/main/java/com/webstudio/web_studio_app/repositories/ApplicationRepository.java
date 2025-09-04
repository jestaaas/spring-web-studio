// com/webstudio/web_studio_app/repositories/ApplicationRepository.java
package com.webstudio.web_studio_app.repositories;

import com.webstudio.web_studio_app.entities.Application;
import com.webstudio.web_studio_app.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @Query("SELECT a FROM Application a JOIN FETCH a.status WHERE a.user = :user ORDER BY a.creationDate DESC")
    List<Application> findByUserWithStatusOrderByCreationDateDesc(@Param("user") User user);

    @Query("SELECT a FROM Application a JOIN FETCH a.user JOIN FETCH a.status ORDER BY a.creationDate DESC")
    List<Application> findAllWithUserDetailsAndStatus();
}