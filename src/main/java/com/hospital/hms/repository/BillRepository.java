package com.hospital.hms.repository;

import com.hospital.hms.model.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BillRepository extends JpaRepository<Bill,Long> {

    List<Bill> findByPatientId(Long patientId);

    List<Bill> findByPaymentStatus(Bill.PaymentStatus status);

    List<Bill> findByAppointmentId(Long appointmentId);

    // Total revenue (sum of all paid bills)
    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Bill b WHERE b.paymentStatus = 'PAID'")
    Double totalRevenue();

    // Monthly revenue
    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0) FROM Bill b
        WHERE b.paymentStatus = 'PAID'
          AND MONTH(b.billDate) = :month
          AND YEAR(b.billDate)  = :year
        """)
    Double monthlyRevenue(@Param("month") int month, @Param("year") int year);

    // Overdue bills (due date passed, still not fully paid)
    @Query("""
        SELECT b FROM Bill b
        WHERE b.dueDate < CURRENT_DATE
          AND b.paymentStatus != 'PAID'
        """)
    List<Bill> findOverdue();

}
