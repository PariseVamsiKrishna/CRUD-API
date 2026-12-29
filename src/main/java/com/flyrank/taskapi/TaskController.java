package com.flyrank.taskapi;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
public class TaskController {

    public record Task(int id, String title, boolean done) {}

    public record CreateTaskRequest(String title) {}

    public record UpdateTaskRequest(String title, Boolean done) {}

    private final List<Task> tasks = new ArrayList<>(List.of(
            new Task(1, "Learn HTTP methods", true),
            new Task(2, "Build CRUD API", false),
            new Task(3, "Test with Swagger UI", false)
    ));
    private int nextId = 4;

    @Operation(summary = "Describe the API")
    @GetMapping("/")
    public Map<String, Object> root() {
        return Map.of(
                "name", "Task API",
                "version", "1.0",
                "endpoints", List.of("/tasks")
        );
    }

    @Operation(summary = "Check server health")
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @Operation(summary = "List all tasks")
    @GetMapping("/tasks")
    public List<Task> listTasks() {
        synchronized (tasks) {
            return new ArrayList<>(tasks);
        }
    }

    @Operation(summary = "Get a single task by ID")
    @ApiResponse(responseCode = "200", description = "Task found", content = @Content(schema = @Schema(implementation = Task.class)))
    @ApiResponse(responseCode = "404", description = "Task not found")
    @GetMapping("/tasks/{id}")
    public ResponseEntity<?> getTask(@PathVariable int id) {
        synchronized (tasks) {
            return tasks.stream()
                    .filter(task -> task.id() == id)
                    .findFirst()
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> notFound(id));
        }
    }

    @Operation(summary = "Create a new task")
    @ApiResponse(responseCode = "201", description = "Task created", content = @Content(schema = @Schema(implementation = Task.class)))
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @PostMapping("/tasks")
    public ResponseEntity<?> createTask(@RequestBody(required = false) CreateTaskRequest request) {
        if (request == null || request.title() == null || request.title().isBlank()) {
            return badRequest("title is required and cannot be empty");
        }
        synchronized (tasks) {
            Task created = new Task(nextId++, request.title().trim(), false);
            tasks.add(created);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        }
    }

    @Operation(summary = "Update a task's title and/or done status")
    @ApiResponse(responseCode = "200", description = "Task updated", content = @Content(schema = @Schema(implementation = Task.class)))
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "404", description = "Task not found")
    @PutMapping("/tasks/{id}")
    public ResponseEntity<?> updateTask(
            @PathVariable int id,
            @RequestBody(required = false) UpdateTaskRequest request
    ) {
        synchronized (tasks) {
            int index = findIndex(id);
            if (index == -1) {
                return notFound(id);
            }
            if (request == null || (request.title() == null && request.done() == null)) {
                return badRequest("Provide title and/or done to update");
            }
            if (request.title() != null && request.title().isBlank()) {
                return badRequest("title cannot be empty");
            }
            Task existing = tasks.get(index);
            String title = request.title() != null ? request.title().trim() : existing.title();
            boolean done = request.done() != null ? request.done() : existing.done();
            Task updated = new Task(id, title, done);
            tasks.set(index, updated);
            return ResponseEntity.ok(updated);
        }
    }

    @Operation(summary = "Delete a task by ID")
    @ApiResponse(responseCode = "204", description = "Task deleted")
    @ApiResponse(responseCode = "404", description = "Task not found")
    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable int id) {
        synchronized (tasks) {
            if (!tasks.removeIf(task -> task.id() == id)) {
                return notFound(id);
            }
            return ResponseEntity.noContent().build();
        }
    }

    private int findIndex(int id) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).id() == id) {
                return i;
            }
        }
        return -1;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson() {
        return badRequest("Invalid JSON request body");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatch() {
        return badRequest("Invalid task id: must be a number");
    }

    private ResponseEntity<Map<String, String>> badRequest(String message) {
        return ResponseEntity.badRequest().body(Map.of("error", message));
    }

    private ResponseEntity<Map<String, String>> notFound(int id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Task " + id + " not found"));
    }
}
