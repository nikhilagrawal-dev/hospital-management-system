package com.hospital.hms.controller;

import com.hospital.hms.dto.AppointmentDto;
import com.hospital.hms.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointment")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    // POST /appointment
    @PostMapping
    public ResponseEntity<AppointmentDto.Response> create(
            @Valid @RequestBody AppointmentDto.Request req) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.create(req));
    }

    // GET /appointment
    @GetMapping
    public ResponseEntity<List<AppointmentDto.Response>> getAll() {
        return ResponseEntity.ok(appointmentService.getAll());
    }

    // GET /appointment/{id}
    @GetMapping("/{id}")
    public ResponseEntity<AppointmentDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getById(id));
    }

    // PUT /appointment/{id}
    @PutMapping("/{id}")
    public ResponseEntity<AppointmentDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody AppointmentDto.UpdateRequest req) {

        return ResponseEntity.ok(appointmentService.update(id, req));
    }

    // DELETE /appointment/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        appointmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // GET /appointment/upcoming
    @GetMapping("/upcoming")
    public ResponseEntity<List<AppointmentDto.Response>> upcoming() {
        return ResponseEntity.ok(appointmentService.getUpcoming());
    }
}