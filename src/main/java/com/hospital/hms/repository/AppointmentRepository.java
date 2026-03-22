package com.hospital.hms.repository;

import com.hospital.hms.model.Appointment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientId(Long patientId);
    List<Appointment> findByDoctorId(Long doctorId);
    List<Appointment> findByStatus(Appointment.Status status);
    List<Appointment> findByAppointmentDate(LocalDate date);

    // ✅ FIX: Fetch Patient + Doctor (for GET ALL)
    @Query("""
        SELECT a FROM Appointment a
        JOIN FETCH a.patient
        JOIN FETCH a.doctor
    """)
    List<Appointment> findAllWithDetails();

    // ✅ FIX: Fetch Patient + Doctor (for GET BY ID)
    @Query("""
        SELECT a FROM Appointment a
        JOIN FETCH a.patient
        JOIN FETCH a.doctor
        WHERE a.id = :id
    """)
    Optional<Appointment> findByIdWithDetails(@Param("id") Long id);

    // Slot check
    @Query("""
        SELECT COUNT(a) > 0 FROM Appointment a
        WHERE a.doctor.id = :doctorId
          AND a.appointmentDate = :date
          AND a.appointmentTime = :time
          AND a.status NOT IN ('CANCELLED', 'NO_SHOW')
    """)
    boolean isSlotTaken(
            @Param("doctorId") Long doctorId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time
    );

    @Query("""
    SELECT a FROM Appointment a
    JOIN FETCH a.patient
    JOIN FETCH a.doctor
    WHERE a.appointmentDate >= CURRENT_DATE
    ORDER BY a.appointmentDate, a.appointmentTime
""")
    List<Appointment> findUpcoming();
}