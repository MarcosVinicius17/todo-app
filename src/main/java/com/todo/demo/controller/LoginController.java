package com.todo.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";  
    }


    @GetMapping("/logout-success")
    public String showLogoutSuccess() {
        return "logout-success"; 
    }

    /*@GetMapping("/")
    public String home() {
        return "redirect:/login";
    }*/
}