package com.rogue.taskmanager.service;

import com.rogue.taskmanager.entity.Task;
import com.rogue.taskmanager.entity.User;
import com.rogue.taskmanager.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    public List<Task> getAllTasksForUser(User user) {
        return taskRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Task> getTasksByCompletionStatus(User user, Boolean completed) {
        return taskRepository.findByUserAndCompletedOrderByDueDateAsc(user, completed);
    }

    public List<Task> getTasksByCategory(User user, String category) {
        return taskRepository.findByUserAndCategoryOrderByDueDateAsc(user, category);
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    public Task updateTask(Task task) {
        return taskRepository.save(task);
    }

    public void deleteTask(Long taskId) {
        taskRepository.deleteById(taskId);
    }

    public Optional<Task> findById(Long taskId) {
        return taskRepository.findById(taskId);
    }

    public long getCompletedTaskCount(User user) {
        return taskRepository.countByUserAndCompleted(user, true);
    }

    public long getTotalTaskCount(User user) {
        return taskRepository.countByUserAndCompleted(user, true) + 
               taskRepository.countByUserAndCompleted(user, false);
    }

    public List<Task> getTodayTasks(User user) {
        return taskRepository.findByUserAndCompletedOrderByDueDateAsc(user, false)
                .stream()
                .filter(task -> task.getDueDate() != null && task.getDueDate().equals(LocalDate.now()))
                .toList();
    }
}