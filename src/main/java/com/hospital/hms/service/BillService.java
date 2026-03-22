package com.hospital.hms.service;

import com.hospital.hms.dto.BillDto;
import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.Bill;
import com.hospital.hms.exception.BadRequestException;        // ✅ ADDED
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.model.Patient;
import com.hospital.hms.repository.AppointmentRepository;
import com.hospital.hms.repository.BillRepository;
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
public class BillService {

    private final BillRepository billRepo;
    private final PatientRepository patientRepo;
    private final AppointmentRepository apptRepo;

    // ── CREATE ───────────────────────────────────────────────
    public BillDto.Response create(BillDto.Request req) {

        Patient patient = patientRepo.findById(req.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", req.getPatientId()));

        Appointment appointment = null;
        if (req.getAppointmentId() != null) {
            appointment = apptRepo.findById(req.getAppointmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", req.getAppointmentId()));
        }

        double total = computeTotal(req);
        Bill.PaymentStatus status = deriveStatus(total, req.getAmountPaid());

        Bill bill = Bill.builder()
                .patient(patient)
                .appointment(appointment)
                .billDate(req.getBillDate())
                .dueDate(req.getDueDate())
                .consultationFee(req.getConsultationFee())
                .medicineCharges(orZero(req.getMedicineCharges()))
                .testCharges(orZero(req.getTestCharges()))
                .otherCharges(orZero(req.getOtherCharges()))
                .totalAmount(total)
                .amountPaid(orZero(req.getAmountPaid()))
                .paymentStatus(status)
                .paymentMethod(req.getPaymentMethod())
                .notes(req.getNotes())
                .build();

        Bill saved = billRepo.save(bill);

        log.info("Bill id={} created for patient={} total=₹{}",
                saved.getId(), patient.getId(), total);

        return toResponse(saved);
    }

    // ── READ ALL ─────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<BillDto.Response> getAll() {
        return billRepo.findAll().stream().map(this::toResponse).toList();
    }

    // ── READ ONE ─────────────────────────────────────────────
    @Transactional(readOnly = true)
    public BillDto.Response getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    // ── UPDATE ───────────────────────────────────────────────
    public BillDto.Response update(Long id, BillDto.Request req) {

        Bill bill = findOrThrow(id);

        double total = computeTotal(req);
        Bill.PaymentStatus status = deriveStatus(total, req.getAmountPaid());

        bill.setConsultationFee(req.getConsultationFee());
        bill.setMedicineCharges(orZero(req.getMedicineCharges()));
        bill.setTestCharges(orZero(req.getTestCharges()));
        bill.setOtherCharges(orZero(req.getOtherCharges()));
        bill.setTotalAmount(total);
        bill.setAmountPaid(orZero(req.getAmountPaid()));
        bill.setPaymentStatus(status);
        bill.setPaymentMethod(req.getPaymentMethod());
        bill.setNotes(req.getNotes());

        return toResponse(billRepo.save(bill));
    }

    // ── DELETE ───────────────────────────────────────────────
    public void delete(Long id) {
        billRepo.delete(findOrThrow(id));
    }

    // ── TOTAL REVENUE ────────────────────────────────────────
    @Transactional(readOnly = true)
    public Double totalRevenue() {
        return billRepo.totalRevenue();
    }

    // ── HELPERS ──────────────────────────────────────────────

    private Bill findOrThrow(Long id) {
        return billRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill", "id", id));
    }

    private double computeTotal(BillDto.Request req) {
        return req.getConsultationFee()
                + orZero(req.getMedicineCharges())
                + orZero(req.getTestCharges())
                + orZero(req.getOtherCharges());
    }

    private Bill.PaymentStatus deriveStatus(double total, Double paid) {
        double p = orZero(paid);
        if (p <= 0) return Bill.PaymentStatus.PENDING;
        if (p >= total) return Bill.PaymentStatus.PAID;
        return Bill.PaymentStatus.PARTIAL;
    }

    private double orZero(Double val) {
        return val != null ? val : 0.0;
    }

    private BillDto.Response toResponse(Bill b) {

        double balance = b.getTotalAmount() - b.getAmountPaid();

        return BillDto.Response.builder()
                .id(b.getId())
                .patientId(b.getPatient().getId())
                .patientName(b.getPatient().getFirstName() + " " + b.getPatient().getLastName())
                .appointmentId(b.getAppointment() != null ? b.getAppointment().getId() : null)
                .billDate(b.getBillDate())
                .dueDate(b.getDueDate())
                .consultationFee(b.getConsultationFee())
                .medicineCharges(b.getMedicineCharges())
                .testCharges(b.getTestCharges())
                .otherCharges(b.getOtherCharges())
                .totalAmount(b.getTotalAmount())
                .amountPaid(b.getAmountPaid())
                .balanceDue(balance)
                .paymentStatus(b.getPaymentStatus())
                .paymentMethod(b.getPaymentMethod())
                .notes(b.getNotes())
                .build();
    }
}
