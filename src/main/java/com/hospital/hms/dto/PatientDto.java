package com.hospital.hms.dto;

import com.hospital.hms.model.Patient;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

public class PatientDto {

    // ── What the CLIENT sends to CREATE/UPDATE ──────────────
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {

        @NotBlank(message = "First name is required")
        private String firstName;

        @NotBlank(message = "Last name is required")
        private String lastName;

        @NotNull(message = "Date of birth is required")
        @Past
        private LocalDate dateOfBirth;

        @NotNull(message = "Gender is required")
        private Patient.Gender gender;

        @Email(message = "Invalid email")
        private String email;

        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone")
        private String phone;

        private String address;
        private String bloodGroup;
        private String medicalHistory;
        private String currentTreatment;
        private String allergies;
        private String emergencyContact;
    }

    // ── What the SERVER sends BACK ───────────────────────────
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {

        private Long id;
        private String firstName;
        private String lastName;
        private String fullName;
        private LocalDate dateOfBirth;
        private int age;                  // computed from DOB
        private Patient.Gender gender;
        private String email;
        private String phone;
        private String address;
        private String bloodGroup;
        private String medicalHistory;
        private String currentTreatment;
        private String allergies;
        private String emergencyContact;
    }

}
