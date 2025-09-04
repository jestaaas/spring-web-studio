// com/webstudio/web_studio_app/dtos/UserRegistrationDto.java
package com.webstudio.web_studio_app.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegistrationDTO {

    @NotEmpty(message = "Email не должен быть пустым")
    @Email(message = "Введите корректный email")
    private String email;

    @NotEmpty(message = "Пароль не должен быть пустым")
    @Size(min = 6, message = "Пароль должен содержать не менее 6 символов")
    private String password;

    @NotEmpty(message = "Повторите пароль")
    private String confirmPassword;
}