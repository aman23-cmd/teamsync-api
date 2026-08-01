package com.aman.taskmanager.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.aman.taskmanager.entity.Task;
import com.aman.taskmanager.exception.ResourceNotFoundException;
import com.aman.taskmanager.exception.UnauthorizedException;
import com.aman.taskmanager.repository.TaskRepository;
import com.aman.taskmanager.repository.TeamMemberRepository;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    private void checkMembership(Long teamId, Long userId) {
        teamMemberRepository.findByTeamIdAndUserId(teamId, userId)
                .orElseThrow(() -> new UnauthorizedException("You are not a member of this team"));
    }

    public Task createTask(Long teamId, String title, String description, Long assignedTo, Long creatorUserId) {
        checkMembership(teamId, creatorUserId);

        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setTeamId(teamId);
        task.setAssignedTo(assignedTo);
        task.setCreatedBy(creatorUserId);

        return taskRepository.save(task);
    }

    public List<Task> getTasksByTeam(Long teamId, Long requestingUserId, Task.Status status) {
        checkMembership(teamId, requestingUserId);

        if (status != null) {
            return taskRepository.findByTeamIdAndStatus(teamId, status);
        }
        return taskRepository.findByTeamId(teamId);
    }

    public Task updateTaskStatus(Long taskId, Task.Status newStatus, Long requestingUserId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        checkMembership(task.getTeamId(), requestingUserId);

        task.setStatus(newStatus);
        return taskRepository.save(task);
    }

    public void deleteTask(Long taskId, Long requestingUserId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        checkMembership(task.getTeamId(), requestingUserId);

        taskRepository.delete(task);
    }

}