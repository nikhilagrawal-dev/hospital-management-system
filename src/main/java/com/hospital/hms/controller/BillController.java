package com.hospital.hms.controller;

import com.hospital.hms.dto.BillDto;
import com.hospital.hms.service.BillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bill")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    // POST /bill
    @PostMapping
    public ResponseEntity<BillDto.Response> create(
            @Valid @RequestBody BillDto.Request req) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billService.create(req));
    }

    // GET /bill
    @GetMapping
    public ResponseEntity<List<BillDto.Response>> getAll() {
        return ResponseEntity.ok(billService.getAll());
    }

    // GET /bill/{id}
    @GetMapping("/{id}")
    public ResponseEntity<BillDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(billService.getById(id));
    }

    // PUT /bill/{id}
    @PutMapping("/{id}")
    public ResponseEntity<BillDto.Response> update(
            @PathVariable Long id,
            @Valid @RequestBody BillDto.Request req) {

        return ResponseEntity.ok(billService.update(id, req));
    }

    // DELETE /bill/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        billService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // GET /bill/revenue
    @GetMapping("/revenue")
    public ResponseEntity<Map<String, Double>> revenue() {
        return ResponseEntity.ok(
                Map.of("totalRevenue", billService.totalRevenue())
        );
    }
}