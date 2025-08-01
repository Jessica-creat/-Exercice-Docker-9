package com.example.crudapi.controller;


import com.example.crudapi.model.Dog;
import com.example.crudapi.repository.DogRepository;
import org.springframework.boot.logging.LogLevel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/dogs")
public class DogController {
    private final DogRepository dogRepository;
    private final RestTemplate restTemplate;
    private final String logsApiUrl = "http://localhost:8081/api/v1/logs";

    public DogController(DogRepository dogRepository, RestTemplate restTemplate) {
        this.dogRepository = dogRepository;
        this.restTemplate = restTemplate;
    }

    @GetMapping
    public List<Dog> getAllDogs() {
        logToApi("INFO", "[CrudAPI] GET /api/v1/dogs", "Fetching all dogs");
        return dogRepository.findAll();
    }

    @GetMapping("/{dogId}")
    public ResponseEntity<Dog> getDogById(@PathVariable Long dogId) {
        Optional<Dog> dog = dogRepository.findById(dogId);
        if (dog.isPresent()) {
            logToApi("INFO", "[CrudAPI] GET /api/v1/dogs/" + dogId, "Fetching dog with id: " + dogId);
            return ResponseEntity.ok(dog.get());
        } else {
            logToApi("ERR", "[CrudAPI] GET /api/v1/dogs/" + dogId, "Dog not found with id: " + dogId);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public Dog createDog(@RequestBody Dog dog) {
        logToApi("INFO", "[CrudAPI] POST /api/v1/dogs", "Creating new dog");
        return dogRepository.save(dog);
    }

    @PutMapping("/{dogId}")
    public ResponseEntity<Dog> updateDog(@PathVariable Long dogId, @RequestBody Dog dogDetails) {
        Optional<Dog> dogOptional = dogRepository.findById(dogId);
        if (dogOptional.isPresent()) {
            Dog dog = dogOptional.get();
            dog.setName(dogDetails.getName());
            dog.setBreed(dogDetails.getBreed());
            dog.setAge(dogDetails.getAge());

            logToApi("INFO", "[CrudAPI] PUT /api/v1/dogs/" + dogId, "Updating dog with id: " + dogId);
            return ResponseEntity.ok(dogRepository.save(dog));
        } else {
            logToApi("ERR", "[CrudAPI] PUT /api/v1/dogs/" + dogId, "Dog not found for update with id: " + dogId);
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{dogId}")
    public ResponseEntity<Void> deleteDog(@PathVariable Long dogId) {
        if (dogRepository.existsById(dogId)) {
            dogRepository.deleteById(dogId);
            logToApi("INFO", "[CrudAPI] DELETE /api/v1/dogs/" + dogId, "Deleting dog with id: " + dogId);
            return ResponseEntity.noContent().build();
        } else {
            logToApi("ERR", "[CrudAPI] DELETE /api/v1/dogs/" + dogId, "Dog not found for deletion with id: " + dogId);
            return ResponseEntity.notFound().build();
        }
    }

    private void logToApi(String level, String source, String message) {
        try {
            LogRequest logRequest = new LogRequest(message, source, LogLevel.valueOf(level));
            restTemplate.postForEntity(logsApiUrl, logRequest, Void.class);
        } catch (Exception e) {
            System.err.println("Failed to send log to Logs API: " + e.getMessage());
        }
    }
}

record LogRequest(String message, String source, LogLevel level) {}
