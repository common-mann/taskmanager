package com.rogue.taskmanager.controller;

import com.rogue.taskmanager.entity.Task;
import com.rogue.taskmanager.entity.User;
import com.rogue.taskmanager.service.TaskService;
import com.rogue.taskmanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping
    public String listTasks(Model model,
                           @RequestParam(value = "filter", required = false) String filter,
                           @RequestParam(value = "category", required = false) String category) {
        User currentUser = getCurrentUser();
        List<Task> tasks;

        if ("completed".equals(filter)) {
            tasks = taskService.getTasksByCompletionStatus(currentUser, true);
            model.addAttribute("currentFilter", "completed");
        } else if ("pending".equals(filter)) {
            tasks = taskService.getTasksByCompletionStatus(currentUser, false);
            model.addAttribute("currentFilter", "pending");
        } else if (category != null && !category.isEmpty()) {
            tasks = taskService.getTasksByCategory(currentUser, category);
            model.addAttribute("currentCategory", category);
        } else {
            tasks = taskService.getAllTasksForUser(currentUser);
            model.addAttribute("currentFilter", "all");
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("newTask", new Task()); // Use newTask instead of task
        model.addAttribute("totalTasks", taskService.getTotalTaskCount(currentUser));
        model.addAttribute("completedTasks", taskService.getCompletedTaskCount(currentUser));
        model.addAttribute("todayTasks", taskService.getTodayTasks(currentUser));

        return "tasks";
    }

    @PostMapping("/add")
    public String addTask(@ModelAttribute("newTask") Task task,
                         @RequestParam(value = "dueDate", required = false) String dueDate,
                         RedirectAttributes redirectAttributes) {
        try {
            User currentUser = getCurrentUser();
            task.setUser(currentUser);
            
            if (dueDate != null && !dueDate.isEmpty()) {
                task.setDueDate(LocalDate.parse(dueDate));
            }
            
            // Ensure completed is not null
            if (task.getCompleted() == null) {
                task.setCompleted(false);
            }
            
            taskService.createTask(task);
            redirectAttributes.addFlashAttribute("success", "Task added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding task: " + e.getMessage());
            e.printStackTrace(); // This will help debug
        }
        return "redirect:/tasks";
    }

    @PostMapping("/{id}/toggle")
    public String toggleTaskCompletion(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Task> taskOpt = taskService.findById(id);
            if (taskOpt.isPresent()) {
                Task task = taskOpt.get();
                // Check if the task belongs to the current user
                if (task.getUser().getId().equals(getCurrentUser().getId())) {
                    task.setCompleted(!task.getCompleted());
                    taskService.updateTask(task);
                    redirectAttributes.addFlashAttribute("success", 
                        "Task marked as " + (task.getCompleted() ? "completed" : "pending"));
                } else {
                    redirectAttributes.addFlashAttribute("error", "You don't have permission to update this task");
                }
            } else {
                redirectAttributes.addFlashAttribute("error", "Task not found");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating task: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/tasks";
    }

    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Task> taskOpt = taskService.findById(id);
            if (taskOpt.isPresent()) {
                Task task = taskOpt.get();
                // Check if the task belongs to the current user
                if (task.getUser().getId().equals(getCurrentUser().getId())) {
                    taskService.deleteTask(id);
                    redirectAttributes.addFlashAttribute("success", "Task deleted successfully!");
                } else {
                    redirectAttributes.addFlashAttribute("error", "You don't have permission to delete this task");
                }
            } else {
                redirectAttributes.addFlashAttribute("error", "Task not found");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting task: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/tasks";
    }
}