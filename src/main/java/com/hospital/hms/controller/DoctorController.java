package com.hospital.hms.controller;

import com.hospital.hms.dto.DoctorDto;
import com.hospital.hms.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    // POST /doctor
    @PostMapping
    public ResponseEntity<DoctorDto.Response> create(
            @Valid @RequestBody DoctorDto.Request req) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(doctorService.create(req));
    }

    // GET /doctor
    @GetMapping
    public ResponseEntity<List<DoctorDto.Response>> getAll() {
        return ResponseEntity.ok(doctorService.getAll());
    }

    // GET /doctor/{id}
    @GetMapping("/{id}")
    public ResponseEntity<DoctorDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getById(id));
    }

    // PUT /doctor/{id}
    @PutMapping("/{id}")
    public ResponseEntity<DoctorDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody DoctorDto.Request req) {

        return ResponseEntity.ok(doctorService.update(id, req));
    }

    // DELETE /doctor/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // GET /doctor/specializations
    @GetMapping("/specializations")
    public ResponseEntity<List<String>> getSpecializations() {
        return ResponseEntity.ok(doctorService.getAllSpecializations());
    }

    // GET /doctor/search?q=keyword
    @GetMapping("/search")
    public ResponseEntity<List<DoctorDto.Response>> search(
            @RequestParam String q) {

        return ResponseEntity.ok(doctorService.search(q));
    }
}