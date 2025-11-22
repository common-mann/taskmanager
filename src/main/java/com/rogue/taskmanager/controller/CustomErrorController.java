package com.rogue.taskmanager.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        
        if (status != null) {
            Integer statusCode = Integer.valueOf(status.toString());
            
            if (statusCode == 404) {
                model.addAttribute("error", "Page not found");
                model.addAttribute("status", "404");
            } else if (statusCode == 403) {
                model.addAttribute("error", "You don't have permission to access this page");
                model.addAttribute("status", "403");
            } else {
                model.addAttribute("error", "Something went wrong");
                model.addAttribute("status", statusCode);
            }
        }
        
        return "error";
    }
}