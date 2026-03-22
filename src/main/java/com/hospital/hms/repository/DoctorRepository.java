package com.hospital.hms.repository;

import com.hospital.hms.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor,Long> {

    Optional<Doctor> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByLicenseNumber(String licenseNumber);

    List<Doctor> findBySpecialization(String specialization);

    List<Doctor> findByStatus(Doctor.Status status);

    // Returns distinct specializations (useful for filter dropdowns)
    @Query("SELECT DISTINCT d.specialization FROM Doctor d ORDER BY d.specialization")
    List<String> findAllSpecializations();

    @Query("""
        SELECT d FROM Doctor d WHERE
        LOWER(d.firstName)      LIKE LOWER(CONCAT('%', :kw, '%')) OR
        LOWER(d.lastName)       LIKE LOWER(CONCAT('%', :kw, '%')) OR
        LOWER(d.specialization) LIKE LOWER(CONCAT('%', :kw, '%'))
        """)
    List<Doctor> search(@Param("kw") String keyword);
}
