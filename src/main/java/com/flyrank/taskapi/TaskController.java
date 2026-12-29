package com.flyrank.taskapi;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
public class TaskController {

    public record Task(int id, String title, boolean done) {}

    private final List<Task> tasks = new ArrayList<>(List.of(
            new Task(1, "Learn HTTP methods", true),
            new Task(2, "Build CRUD API", false),
            new Task(3, "Test with Swagger UI", false)
    ));

    @GetMapping("/")
    public Map<String, Object> root() {
        return Map.of(
                "name", "Task API",
                "version", "1.0",
                "endpoints", List.of("/tasks")
        );
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/tasks")
    public List<Task> listTasks() {
        synchronized (tasks) {
            return new ArrayList<>(tasks);
        }
    }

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

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatch() {
        return ResponseEntity.badRequest().body(Map.of("error", "Invalid task id: must be a number"));
    }

    private ResponseEntity<Map<String, String>> notFound(int id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Task " + id + " not found"));
    }
}
