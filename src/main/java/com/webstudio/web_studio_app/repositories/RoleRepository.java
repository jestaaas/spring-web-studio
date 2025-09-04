// com/webstudio/web_studio_app/repositories/RoleRepository.java
package com.webstudio.web_studio_app.repositories;

import com.webstudio.web_studio_app.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}