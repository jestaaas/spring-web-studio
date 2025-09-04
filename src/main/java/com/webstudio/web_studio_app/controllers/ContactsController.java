package com.webstudio.web_studio_app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class ContactsController {

    @GetMapping("/contacts")
    public String contacts() {
        return "contacts";
    }
    
}
