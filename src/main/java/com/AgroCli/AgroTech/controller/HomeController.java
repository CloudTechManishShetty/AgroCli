package com.AgroCli.AgroTech.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;



@Controller
public class HomeController {
    @GetMapping("/")
    public String home() {
        return "login1";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login1";
    }

    @GetMapping("/signUp")
    public String signUpPage() {
        return "signUp1";
    }
    
    @GetMapping("/dashboard")
    public String dashboardPage() {
        return "dashboard";
    }

    @GetMapping("/farm")
    public String farmPage() {
        return "farm";
    }

    @GetMapping("/about")
    public String aboutPage() {
        return "about";
    }   

    @GetMapping("/agrocli-bot")
    public String agrocliBotPage() {
        return "agroCliBot";
    }

    @GetMapping("/community-page")
    public String communityPage() {
        return "community";
    }
}
