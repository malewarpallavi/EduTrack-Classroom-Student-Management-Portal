package com.edutrack.edutrack.controller;

import com.edutrack.edutrack.model.Batch;
import com.edutrack.edutrack.repository.BatchRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
public class BatchController {

    private final BatchRepository batchRepository;

    public BatchController(BatchRepository batchRepository) {
        this.batchRepository = batchRepository;
    }

    @GetMapping
    public List<Batch> getAll() {
        return batchRepository.findAll();
    }

    @GetMapping("/{id}")
    public Batch getOne(@PathVariable String id) {
        return batchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Batch not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Batch create(@Valid @RequestBody Batch batch) {
        batch.setId(null);
        return batchRepository.save(batch);
    }

    @PutMapping("/{id}")
    public Batch update(@PathVariable String id, @Valid @RequestBody Batch batch) {
        if (!batchRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Batch not found");
        }
        batch.setId(id);
        return batchRepository.save(batch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        if (!batchRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Batch not found");
        }
        batchRepository.deleteById(id);
    }
}