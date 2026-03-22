package com.hospital.hms.controller;

import com.hospital.hms.dto.PatientDto;
import com.hospital.hms.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    // POST /patient
    @PostMapping
    public ResponseEntity<PatientDto.Response> create(
            @Valid @RequestBody PatientDto.Request req) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(patientService.create(req));
    }

    // GET /patient
    @GetMapping
    public ResponseEntity<List<PatientDto.Response>> getAll() {
        return ResponseEntity.ok(patientService.getAll());
    }

    // GET /patient/{id}
    @GetMapping("/{id}")
    public ResponseEntity<PatientDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(patientService.getById(id));
    }

    // PUT /patient/{id}
    @PutMapping("/{id}")
    public ResponseEntity<PatientDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody PatientDto.Request req) {

        return ResponseEntity.ok(patientService.update(id, req));
    }

    // DELETE /patient/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        patientService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // GET /patient/search?q=keyword
    @GetMapping("/search")
    public ResponseEntity<List<PatientDto.Response>> search(
            @RequestParam String q) {

        return ResponseEntity.ok(patientService.search(q));
    }
}