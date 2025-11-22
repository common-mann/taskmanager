package com.rogue.taskmanager.repository;

import com.rogue.taskmanager.entity.Task;
import com.rogue.taskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserOrderByCreatedAtDesc(User user);
    List<Task> findByUserAndCompletedOrderByDueDateAsc(User user, Boolean completed);
    List<Task> findByUserAndCategoryOrderByDueDateAsc(User user, String category);
    long countByUserAndCompleted(User user, Boolean completed);
    long countByUser(User user); // Added this method

}