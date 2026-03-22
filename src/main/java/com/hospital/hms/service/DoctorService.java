package com.hospital.hms.service;

import com.hospital.hms.dto.DoctorDto;
import com.hospital.hms.model.Doctor;
import com.hospital.hms.exception.BadRequestException;        // ✅ ADDED
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.exception.DuplicateResourceException;
import com.hospital.hms.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorDto.Response create(DoctorDto.Request req) {
        if (doctorRepository.existsByEmail(req.getEmail()))
            throw new DuplicateResourceException("Email already registered");

        if (req.getLicenseNumber() != null
                && doctorRepository.existsByLicenseNumber(req.getLicenseNumber()))
            throw new DuplicateResourceException("License number already exists");

        Doctor saved = doctorRepository.save(toEntity(req));
        log.info("Doctor created id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<DoctorDto.Response> getAll() {
        return doctorRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DoctorDto.Response getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public DoctorDto.Response update(Long id, DoctorDto.Request req) {
        Doctor doctor = findOrThrow(id);

        if (!doctor.getEmail().equals(req.getEmail())
                && doctorRepository.existsByEmail(req.getEmail()))
            throw new DuplicateResourceException("Email already in use");

        updateFields(doctor, req);
        return toResponse(doctorRepository.save(doctor));
    }

    public void delete(Long id) {
        doctorRepository.delete(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<DoctorDto.Response> search(String keyword) {
        return doctorRepository.search(keyword).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<String> getAllSpecializations() {
        return doctorRepository.findAllSpecializations();
    }

    private Doctor findOrThrow(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", id));
    }

    private Doctor toEntity(DoctorDto.Request r) {
        return Doctor.builder()
                .firstName(r.getFirstName()).lastName(r.getLastName())
                .specialization(r.getSpecialization())
                .qualifications(r.getQualifications())
                .email(r.getEmail()).phone(r.getPhone())
                .licenseNumber(r.getLicenseNumber())
                .yearsOfExperience(r.getYearsOfExperience())
                .consultationFee(r.getConsultationFee())
                .availability(r.getAvailability())
                .status(r.getStatus() != null ? r.getStatus() : Doctor.Status.ACTIVE)
                .build();
    }

    private void updateFields(Doctor d, DoctorDto.Request r) {
        d.setFirstName(r.getFirstName());     d.setLastName(r.getLastName());
        d.setSpecialization(r.getSpecialization());
        d.setQualifications(r.getQualifications());
        d.setEmail(r.getEmail());             d.setPhone(r.getPhone());
        d.setLicenseNumber(r.getLicenseNumber());
        d.setYearsOfExperience(r.getYearsOfExperience());
        d.setConsultationFee(r.getConsultationFee());
        d.setAvailability(r.getAvailability());
        if (r.getStatus() != null) d.setStatus(r.getStatus());
    }

    private DoctorDto.Response toResponse(Doctor d) {
        return DoctorDto.Response.builder()
                .id(d.getId())
                .firstName(d.getFirstName()).lastName(d.getLastName())
                .fullName("Dr. " + d.getFirstName() + " " + d.getLastName())
                .specialization(d.getSpecialization())
                .qualifications(d.getQualifications())
                .email(d.getEmail()).phone(d.getPhone())
                .licenseNumber(d.getLicenseNumber())
                .yearsOfExperience(d.getYearsOfExperience())
                .consultationFee(d.getConsultationFee())
                .availability(d.getAvailability())
                .status(d.getStatus())
                .build();
    }
}