package main.java.com.rogue.taskmanager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "home"; // This will resolve to src/main/resources/templates/home.html
    }
    
    @GetMapping("/login")
    public String login() {
        return "login"; // This will resolve to src/main/resources/templates/login.html
    }
    
    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard"; // This will resolve to src/main/resources/templates/dashboard.html
    }
}