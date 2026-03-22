package com.hospital.hms.dto;

import com.hospital.hms.model.Doctor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;


public class DoctorDto {

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor

    public static class Request {

        @NotBlank
        private String firstName;
        @NotBlank private String lastName;
        @NotBlank private String specialization;

        private String qualifications;

        @Email
        @NotBlank
        private String email;

        @Pattern(regexp = "^[+]?[0-9]{10,15}$")
        private String phone;

        private String licenseNumber;

        @Min(0) private Integer yearsOfExperience;

        @Min(0) private Double consultationFee;

        private String availability;
        private Doctor.Status status;
    }


    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private String firstName;
        private String lastName;
        private String fullName;
        private String specialization;
        private String qualifications;
        private String email;
        private String phone;
        private String licenseNumber;
        private Integer yearsOfExperience;
        private Double consultationFee;
        private String availability;
        private Doctor.Status status;
    }
}
