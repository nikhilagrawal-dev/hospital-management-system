package com.hospital.hms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "First Name is Required")
    @Column(name = "first_name",nullable = false)
    private String firstName;

    @NotBlank(message = "Last Name is Required")
    @Column(name = "last_name",nullable = false)
    private String lastName;


    @NotNull(message = "Date of Birth is Required")
    @Past(message = "Date of birth Must be in Past")
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Email
    @Column(unique = true)
    private String email;


    @Pattern(
            regexp = "^[+]?[0-9]{10,15}$",
            message = "Invalid phone number"
    )
    private String phone;

    private String address;

    @Column(name = "blood_group")
    private String bloodGroup;

    @Column(name = "medical_history",columnDefinition = "Text")
    private String medicalHistory;

    @Column(name = "current_treatment",columnDefinition = "Text")
    private String currentTreatment;

    private String allergies;

    @Column(name = "emergency_contact")
    private String emergencyContact;


    public enum Gender {
        MALE,
        FEMALE,
        OTHER
    }
}
