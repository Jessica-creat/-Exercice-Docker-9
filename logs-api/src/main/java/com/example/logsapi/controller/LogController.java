package com.example.logsapi.controller;

import com.example.logsapi.model.Log;
import com.example.logsapi.model.LogLevel;
import com.example.logsapi.repository.LogRepository;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/logs")
public class LogController {
    private final LogRepository logRepository;

    public LogController(LogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @GetMapping
    public List<Log> getAllLogs() {
        return logRepository.findAll();
    }

    @PostMapping
    public Log createLog(@RequestBody Log log) {
        log.setTimestamp(Instant.now());
        return logRepository.save(log);
    }
}
