// com/webstudio/web_studio_app/config/DataInitializer.java
package com.webstudio.web_studio_app.config;

import com.webstudio.web_studio_app.entities.ApplicationStatus; // Импорт
import com.webstudio.web_studio_app.entities.Role;
import com.webstudio.web_studio_app.entities.User;
import com.webstudio.web_studio_app.repositories.ApplicationStatusRepository; // Импорт
import com.webstudio.web_studio_app.repositories.RoleRepository;
import com.webstudio.web_studio_app.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationStatusRepository applicationStatusRepository; // <-- Добавлено

    // Имена статусов как константы для удобства
    public static final String DEFAULT_APPLICATION_STATUS = "Новая";


    @Override
    public void run(String... args) throws Exception {
        createRoleIfNotExists("USER");
        createRoleIfNotExists("ADMIN");
        
        // Создание статуса заявки
        createApplicationStatusIfNotExists(DEFAULT_APPLICATION_STATUS);
        createApplicationStatusIfNotExists("В обработке");
        createApplicationStatusIfNotExists("Завершена");
        createApplicationStatusIfNotExists("Отклонена");


        String adminEmail = "admin@example.com";
        if (!userRepository.existsByEmail(adminEmail)) {
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseThrow(() -> new RuntimeException("Критическая ошибка: Роль ADMIN не найдена."));
            
            User adminUser = User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode("adminpassword"))
                    .role(adminRole)
                    .build();
            userRepository.save(adminUser);
            System.out.println("Пользователь-администратор " + adminEmail + " создан.");
        }
    }

    private void createRoleIfNotExists(String roleName) {
        if (roleRepository.findByName(roleName).isEmpty()) {
            Role role = Role.builder().name(roleName).build();
            roleRepository.save(role);
            System.out.println("Роль '" + roleName + "' создана.");
        }
    }

    private void createApplicationStatusIfNotExists(String statusName) { // <-- Новый метод
        if (applicationStatusRepository.findByName(statusName).isEmpty()) {
            ApplicationStatus status = ApplicationStatus.builder().name(statusName).build();
            applicationStatusRepository.save(status);
            System.out.println("Статус заявки '" + statusName + "' создан.");
        }
    }
}