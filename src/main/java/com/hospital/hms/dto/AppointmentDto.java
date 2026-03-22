package com.hospital.hms.dto;

import com.hospital.hms.model.Appointment;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentDto {

    // ── REQUEST ─────────────────────────────
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {

        @NotNull(message = "Patient ID is required")
        private Long patientId;

        @NotNull(message = "Doctor ID is required")
        private Long doctorId;

        @NotNull
        private LocalDate appointmentDate;

        @NotNull
        private LocalTime appointmentTime;

        private String reason;
        private String notes;
    }

    // ── RESPONSE ────────────────────────────
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {

        private Long id;

        // Patient
        private Long patientId;
        private String patientName;

        // Doctor
        private Long doctorId;
        private String doctorName;
        private String doctorSpecialization;

        // Appointment
        private LocalDate appointmentDate;
        private LocalTime appointmentTime;

        private Appointment.Status status;

        private String reason;
        private String notes;
        private String diagnosis;
        private String prescription;
    }

    // ── UPDATE REQUEST ──────────────────────
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateRequest {

        private Appointment.Status status;

        private LocalDate appointmentDate;
        private LocalTime appointmentTime;

        private String reason;
        private String notes;
        private String diagnosis;
        private String prescription;
    }
}