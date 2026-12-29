package com.flyrank.taskapi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaskController {

    @GetMapping("/")
    public String hello() {
        return "Hello, world! Task API is running.";
    }
}
