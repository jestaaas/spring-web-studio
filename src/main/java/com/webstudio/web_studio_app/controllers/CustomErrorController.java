package com.webstudio.web_studio_app.controllers; // Укажите ваш пакет

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        String pageTitle = "Произошла ошибка";
        String mainErrorMessage = "Упс! Что-то пошло не так.";
        String detailedMessage = "Пожалуйста, попробуйте еще раз позже или свяжитесь с поддержкой.";
        String statusCodeStr = "Неизвестно";
        Integer statusCodeInt = null;


        if (status != null) {
            statusCodeInt = Integer.valueOf(status.toString());
            statusCodeStr = String.valueOf(statusCodeInt);
            model.addAttribute("statusCode", statusCodeInt);

            if (statusCodeInt == HttpStatus.NOT_FOUND.value()) {
                pageTitle = "Страница не найдена (404)";
                mainErrorMessage = "Ошибка 404: Страница не найдена";
                detailedMessage = "Запрашиваемая вами страница не существует. Возможно, она была удалена, перемещена или вы ввели неверный адрес.";
            } else if (statusCodeInt == HttpStatus.FORBIDDEN.value()) {
                pageTitle = "Доступ запрещен (403)";
                mainErrorMessage = "Ошибка 403: Доступ запрещен";
                detailedMessage = "У вас нет необходимых прав для просмотра этой страницы. Если вы считаете, что это ошибка, обратитесь к администратору.";
            } else if (statusCodeInt == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                pageTitle = "Внутренняя ошибка сервера (500)";
                mainErrorMessage = "Ошибка 500: Внутренняя ошибка сервера";
                detailedMessage = "На нашей стороне произошла техническая неполадка. Мы уже работаем над ее устранением. Приносим извинения за неудобства.";
            } else {
                 pageTitle = "Ошибка " + statusCodeStr;
                 mainErrorMessage = "Произошла ошибка " + statusCodeStr;
                 detailedMessage = "При обработке вашего запроса возникла непредвиденная ситуация.";
            }
        }

        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("mainErrorMessage", mainErrorMessage);
        model.addAttribute("detailedMessage", detailedMessage);
        return "error-page";
    }
}