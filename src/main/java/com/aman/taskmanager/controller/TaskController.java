package com.aman.taskmanager.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aman.taskmanager.entity.Task;
import com.aman.taskmanager.service.TaskService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PostMapping("/teams/{teamId}/tasks")
    public ResponseEntity<?> createTask(@PathVariable Long teamId,
                                         @RequestBody Map<String, Object> body,
                                         HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String title = (String) body.get("title");
        String description = (String) body.get("description");
        Long assignedTo = body.get("assignedTo") != null ? Long.valueOf(body.get("assignedTo").toString()) : null;

        Task task = taskService.createTask(teamId, title, description, assignedTo, userId);
        return new ResponseEntity<>(task, HttpStatus.CREATED);
    }

    @GetMapping("/teams/{teamId}/tasks")
    public ResponseEntity<?> getTasks(@PathVariable Long teamId,
                                       @RequestParam(required = false) Task.Status status,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Task> tasks = taskService.getTasksByTeam(teamId, userId, status);
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }

    @PatchMapping("/tasks/{taskId}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long taskId,
                                           @RequestBody Map<String, String> body,
                                           HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Task.Status newStatus = Task.Status.valueOf(body.get("status"));

        Task task = taskService.updateTaskStatus(taskId, newStatus, userId);
        return new ResponseEntity<>(task, HttpStatus.OK);
    }

    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<?> deleteTask(@PathVariable Long taskId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        taskService.deleteTask(taskId, userId);
        return new ResponseEntity<>("Task deleted", HttpStatus.OK);
    }

}