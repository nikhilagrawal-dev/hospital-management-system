package com.hospital.hms.service;

import com.hospital.hms.dto.PatientDto;
import com.hospital.hms.model.Patient;
import com.hospital.hms.repository.PatientRepository;
import com.hospital.hms.exception.BadRequestException;        // ✅ ADDED
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.exception.DuplicateResourceException;        // ✅ ADDED;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service                   // Registers as a Spring bean
@RequiredArgsConstructor   // Lombok: injects final fields via constructor
@Slf4j                     // Lombok: adds log.info(), log.error(), etc.
@Transactional             // All methods wrapped in DB transaction by default
public class PatientService {

    private final PatientRepository patientRepository;

    // ── CREATE ───────────────────────────────────────────────
    public PatientDto.Response create(PatientDto.Request req) {
        log.info("Creating patient: {} {}", req.getFirstName(), req.getLastName());

        if (req.getEmail() != null && patientRepository.existsByEmail(req.getEmail())) {
            throw new DuplicateResourceException(
                    "Patient with email '" + req.getEmail() + "' already exists"
            );
        }

        Patient patient = toEntity(req);
        Patient saved = patientRepository.save(patient);

        log.info("Patient created with id={}", saved.getId());
        return toResponse(saved);
    }

    // ── READ ALL ─────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<PatientDto.Response> getAll() {
        return patientRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ── READ ONE ─────────────────────────────────────────────
    @Transactional(readOnly = true)
    public PatientDto.Response getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    // ── UPDATE ───────────────────────────────────────────────
    public PatientDto.Response update(Long id, PatientDto.Request req) {
        Patient patient = findOrThrow(id);

        // If email is changing, check uniqueness
        if (req.getEmail() != null
                && !req.getEmail().equals(patient.getEmail())
                && patientRepository.existsByEmail(req.getEmail())) {
            throw new DuplicateResourceException("Email already in use");
        }

        updateFields(patient, req);
        return toResponse(patientRepository.save(patient));
    }

    // ── DELETE ───────────────────────────────────────────────
    public void delete(Long id) {
        Patient patient = findOrThrow(id);
        patientRepository.delete(patient);
        log.info("Patient id={} deleted", id);
    }

    // ── SEARCH ───────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<PatientDto.Response> search(String keyword) {
        return patientRepository.search(keyword)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ══════════════════════════════════════════════════════════
    // Private helpers
    // ══════════════════════════════════════════════════════════

    private Patient findOrThrow(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient", "id", id)
                );
    }

    private Patient toEntity(PatientDto.Request req) {
        return Patient.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .dateOfBirth(req.getDateOfBirth())
                .gender(req.getGender())
                .email(req.getEmail())
                .phone(req.getPhone())
                .address(req.getAddress())
                .bloodGroup(req.getBloodGroup())
                .medicalHistory(req.getMedicalHistory())
                .currentTreatment(req.getCurrentTreatment())
                .allergies(req.getAllergies())
                .emergencyContact(req.getEmergencyContact())
                .build();
    }

    private void updateFields(Patient p, PatientDto.Request req) {
        p.setFirstName(req.getFirstName());
        p.setLastName(req.getLastName());
        p.setDateOfBirth(req.getDateOfBirth());
        p.setGender(req.getGender());
        p.setEmail(req.getEmail());
        p.setPhone(req.getPhone());
        p.setAddress(req.getAddress());
        p.setBloodGroup(req.getBloodGroup());
        p.setMedicalHistory(req.getMedicalHistory());
        p.setCurrentTreatment(req.getCurrentTreatment());
        p.setAllergies(req.getAllergies());
        p.setEmergencyContact(req.getEmergencyContact());
    }

    private PatientDto.Response toResponse(Patient p) {
        int age = p.getDateOfBirth() != null
                ? Period.between(p.getDateOfBirth(), LocalDate.now()).getYears()
                : 0;

        return PatientDto.Response.builder()
                .id(p.getId())
                .firstName(p.getFirstName())
                .lastName(p.getLastName())
                .fullName(p.getFirstName() + " " + p.getLastName())
                .dateOfBirth(p.getDateOfBirth())
                .age(age)
                .gender(p.getGender())
                .email(p.getEmail())
                .phone(p.getPhone())
                .address(p.getAddress())
                .bloodGroup(p.getBloodGroup())
                .medicalHistory(p.getMedicalHistory())
                .currentTreatment(p.getCurrentTreatment())
                .allergies(p.getAllergies())
                .emergencyContact(p.getEmergencyContact())
                .build();
    }
}