package com.hospital.hms.service;

import com.hospital.hms.dto.AppointmentDto;
import com.hospital.hms.exception.BadRequestException;        // ✅ ADDED
import com.hospital.hms.exception.ResourceNotFoundException; // ✅ ADDED
import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.Doctor;
import com.hospital.hms.model.Patient;
import com.hospital.hms.repository.AppointmentRepository;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AppointmentService {

    private final AppointmentRepository apptRepo;
    private final PatientRepository patientRepo;
    private final DoctorRepository doctorRepo;

    // CREATE
    public AppointmentDto.Response create(AppointmentDto.Request req) {

        Patient patient = patientRepo.findById(req.getPatientId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient", "id", req.getPatientId())
                );

        Doctor doctor = doctorRepo.findById(req.getDoctorId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Doctor", "id", req.getDoctorId())
                );

        if (doctor.getStatus() != Doctor.Status.ACTIVE)
            throw new BadRequestException("Doctor not available");

        if (apptRepo.isSlotTaken(doctor.getId(), req.getAppointmentDate(), req.getAppointmentTime()))
            throw new BadRequestException("Slot already booked");

        Appointment saved = apptRepo.save(
                Appointment.builder()
                        .patient(patient)
                        .doctor(doctor)
                        .appointmentDate(req.getAppointmentDate())
                        .appointmentTime(req.getAppointmentTime())
                        .reason(req.getReason())
                        .notes(req.getNotes())
                        .status(Appointment.Status.SCHEDULED)
                        .build()
        );

        return toResponse(saved);
    }

    // GET ALL
    @Transactional(readOnly = true)
    public List<AppointmentDto.Response> getAll() {
        return apptRepo.findAllWithDetails()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public AppointmentDto.Response getById(Long id) {
        Appointment a = apptRepo.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Appointment", "id", id)
                );

        return toResponse(a);
    }

    // UPDATE
    public AppointmentDto.Response update(Long id, AppointmentDto.UpdateRequest req) {

        Appointment appt = apptRepo.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Appointment", "id", id)
                );

        if (req.getAppointmentDate() != null)
            appt.setAppointmentDate(req.getAppointmentDate());

        if (req.getAppointmentTime() != null)
            appt.setAppointmentTime(req.getAppointmentTime());

        if (req.getStatus() != null)
            appt.setStatus(req.getStatus());

        if (req.getReason() != null)
            appt.setReason(req.getReason());

        if (req.getNotes() != null)
            appt.setNotes(req.getNotes());

        if (req.getDiagnosis() != null)
            appt.setDiagnosis(req.getDiagnosis());

        if (req.getPrescription() != null)
            appt.setPrescription(req.getPrescription());

        return toResponse(apptRepo.save(appt));
    }

    // DELETE
    public void delete(Long id) {
        apptRepo.deleteById(id);
    }

    // GET UPCOMING
    @Transactional(readOnly = true)
    public List<AppointmentDto.Response> getUpcoming() {
        return apptRepo.findUpcoming()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // DTO MAPPING
    private AppointmentDto.Response toResponse(Appointment a) {
        return AppointmentDto.Response.builder()
                .id(a.getId())
                .patientId(a.getPatient().getId())
                .patientName(a.getPatient().getFirstName() + " " + a.getPatient().getLastName())
                .doctorId(a.getDoctor().getId())
                .doctorName("Dr. " + a.getDoctor().getFirstName() + " " + a.getDoctor().getLastName())
                .doctorSpecialization(a.getDoctor().getSpecialization())
                .appointmentDate(a.getAppointmentDate())
                .appointmentTime(a.getAppointmentTime())
                .status(a.getStatus())
                .reason(a.getReason())
                .notes(a.getNotes())
                .diagnosis(a.getDiagnosis())
                .prescription(a.getPrescription())
                .build();
    }
}