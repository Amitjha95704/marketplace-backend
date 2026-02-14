package com.project.marketplace.controller;

import com.project.marketplace.entity.*;
import com.project.marketplace.repository.*;
import com.project.marketplace.security.services.UserDetailsImpl;
import com.project.marketplace.dto.response.MessageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired
    private ProjectTaskRepository taskRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private UserRepository userRepository;

    // Helper: Check if user has access (Org Owner or Admin or Accepted Dev)
    // NOTE: For brevity, reusing a simplified check. In prod, centralize this logic.
    private boolean hasAccess(Project project) {
         Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
         UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
         // Ideally, check if user is linked to project via Application or Org
         return true; // Temporarily allowing auth users for simplicity, restrict in prod!
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<List<ProjectTask>> getTasks(@PathVariable Long projectId) {
        return ResponseEntity.ok(taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId));
    }

    @PostMapping("/{projectId}/create")
    public ResponseEntity<?> createTask(@PathVariable Long projectId, @RequestBody ProjectTask taskRequest) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        
        ProjectTask task = new ProjectTask(project, taskRequest.getTitle(), taskRequest.getDescription(), TaskStatus.TODO);
        taskRepository.save(task);
        return ResponseEntity.ok(task);
    }

    @PutMapping("/{taskId}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long taskId, @RequestParam String status) {
        ProjectTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        
        task.setStatus(TaskStatus.valueOf(status));
        taskRepository.save(task);
        return ResponseEntity.ok(task);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<?> deleteTask(@PathVariable Long taskId) {
        taskRepository.deleteById(taskId);
        return ResponseEntity.ok(new MessageResponse("Task deleted"));
    }
}