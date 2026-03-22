package com.hospital.hms.dto;

import com.hospital.hms.model.Bill;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

public class BillDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {

        @NotNull
        private Long patientId;
        private Long appointmentId;      // optional

        @NotNull private LocalDate billDate;
        private LocalDate dueDate;

        @NotNull @Min(0)
        private Double consultationFee;

        private Double medicineCharges;  // defaults to 0
        private Double testCharges;
        private Double otherCharges;

        private Double amountPaid;
        private String paymentMethod;    // CASH, CARD, UPI
        private String notes;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private Long patientId;
        private String patientName;
        private Long appointmentId;
        private LocalDate billDate;
        private LocalDate dueDate;
        private Double consultationFee;
        private Double medicineCharges;
        private Double testCharges;
        private Double otherCharges;
        private Double totalAmount;      // auto-computed
        private Double amountPaid;
        private Double balanceDue;       // totalAmount - amountPaid
        private Bill.PaymentStatus paymentStatus;
        private String paymentMethod;
        private String notes;
    }

}
