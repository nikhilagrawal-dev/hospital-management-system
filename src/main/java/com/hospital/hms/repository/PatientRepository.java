package com.hospital.hms.repository;

import com.hospital.hms.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient,Long> {

    // Spring generates: SELECT * FROM patients WHERE email = ?
    Optional<Patient> findByEmail(String email);

    // Spring generates: SELECT CASE WHEN COUNT(*)>0 THEN true ...
    boolean existsByEmail(String email);

    @Query("""
        SELECT p FROM Patient p WHERE
        LOWER(p.firstName) LIKE LOWER(CONCAT('%', :kw, '%')) OR
        LOWER(p.lastName)  LIKE LOWER(CONCAT('%', :kw, '%')) OR
        LOWER(p.email)     LIKE LOWER(CONCAT('%', :kw, '%')) OR
        p.phone            LIKE CONCAT('%', :kw, '%')
        """)
    List<Patient> search(@Param("kw") String keyword);

    List<Patient> findByBloodGroup(String bloodGroup);

    List<Patient> findByGender(Patient.Gender gender);
}
