package com.parking.system.service;

import com.parking.system.dto.CheckInRequest;
import com.parking.system.dto.ParkingStatsDTO;
import com.parking.system.exception.ParkingException;
import com.parking.system.model.ParkingRecord;
import com.parking.system.model.ParkingSlot;
import com.parking.system.repository.ParkingRecordRepository;
import com.parking.system.repository.ParkingSlotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ParkingService {

    private final ParkingSlotRepository slotRepository;
    private final ParkingRecordRepository recordRepository;

    @Value("${parking.hourly-rate:2.50}")
    private double hourlyRate;

    // ──────────────────────────────────────────────
    //  CHECK IN
    // ──────────────────────────────────────────────

    @Transactional
    public ParkingRecord checkIn(CheckInRequest request) {
        log.info("Processing check-in for license plate: {}", request.getLicensePlate());

        // Check if vehicle already parked
        recordRepository.findByLicensePlateAndStatus(
                request.getLicensePlate().toUpperCase(), ParkingRecord.RecordStatus.ACTIVE)
                .ifPresent(r -> {
                    throw new ParkingException("Vehicle with plate " + request.getLicensePlate()
                            + " is already parked at slot " + r.getParkingSlot().getSlotNumber());
                });

        // Find available slot
        ParkingSlot.SlotType slotType = ParkingSlot.SlotType.valueOf(request.getSlotType().toUpperCase());
        List<ParkingSlot> available = slotRepository.findFirstAvailableByType(slotType);

        if (available.isEmpty()) {
            throw new ParkingException("No available " + slotType + " slots at the moment.");
        }

        ParkingSlot slot = available.get(0);
        slot.setOccupied(true);
        slotRepository.save(slot);

        // Create parking record
        ParkingRecord record = new ParkingRecord();
        record.setTicketNumber(generateTicketNumber());
        record.setLicensePlate(request.getLicensePlate().toUpperCase());
        record.setDriverName(request.getDriverName());
        record.setVehicleType(request.getVehicleType());
        record.setParkingSlot(slot);
        record.setCheckInTime(LocalDateTime.now());
        record.setStatus(ParkingRecord.RecordStatus.ACTIVE);

        ParkingRecord saved = recordRepository.save(record);
        log.info("Check-in successful. Ticket: {}, Slot: {}", saved.getTicketNumber(), slot.getSlotNumber());
        return saved;
    }

    // ──────────────────────────────────────────────
    //  CHECK OUT
    // ──────────────────────────────────────────────

    @Transactional
    public ParkingRecord checkOut(String ticketNumber) {
        log.info("Processing check-out for ticket: {}", ticketNumber);

        ParkingRecord record = recordRepository.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new ParkingException("Ticket not found: " + ticketNumber));

        if (record.getStatus() == ParkingRecord.RecordStatus.COMPLETED) {
            throw new ParkingException("This ticket has already been checked out.");
        }

        LocalDateTime checkOut = LocalDateTime.now();
        record.setCheckOutTime(checkOut);

        // Calculate duration in hours (minimum 1 hour)
        long minutes = ChronoUnit.MINUTES.between(record.getCheckInTime(), checkOut);
        double hours = Math.max(1.0, Math.ceil(minutes / 60.0));
        record.setTotalHours(hours);

        // Calculate fee based on slot type
        double rate = getRateForSlotType(record.getParkingSlot().getSlotType());
        BigDecimal fee = BigDecimal.valueOf(hours * rate).setScale(2, RoundingMode.HALF_UP);
        record.setTotalFee(fee);
        record.setStatus(ParkingRecord.RecordStatus.COMPLETED);

        // Free up the slot
        ParkingSlot slot = record.getParkingSlot();
        slot.setOccupied(false);
        slotRepository.save(slot);

        ParkingRecord updated = recordRepository.save(record);
        log.info("Check-out complete. Ticket: {}, Fee: ${}, Hours: {}", ticketNumber, fee, hours);
        return updated;
    }

    // ──────────────────────────────────────────────
    //  SEARCH & QUERIES
    // ──────────────────────────────────────────────

    public ParkingRecord findByTicket(String ticketNumber) {
        return recordRepository.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new ParkingException("Ticket not found: " + ticketNumber));
    }

    public List<ParkingRecord> getActiveRecords() {
        return recordRepository.findByStatusOrderByCheckInTimeDesc(ParkingRecord.RecordStatus.ACTIVE);
    }

    public List<ParkingRecord> getAllRecords() {
        return recordRepository.findAllByOrderByCheckInTimeDesc();
    }

    public List<ParkingRecord> searchByLicensePlate(String plate) {
        return recordRepository.searchByLicensePlate(plate);
    }

    public List<ParkingSlot> getAllSlots() {
        return slotRepository.findAllByOrderBySlotTypeAscSlotNumberAsc();
    }

    public List<ParkingSlot> getAvailableSlots(String slotType) {
        ParkingSlot.SlotType type = ParkingSlot.SlotType.valueOf(slotType.toUpperCase());
        return slotRepository.findBySlotTypeAndIsOccupied(type, false);
    }

    // ──────────────────────────────────────────────
    //  STATS DASHBOARD
    // ──────────────────────────────────────────────

    public ParkingStatsDTO getStats() {
        long total = slotRepository.count();
        long occupied = slotRepository.countByIsOccupied(true);
        long available = total - occupied;

        long vip = slotRepository.countBySlotType(ParkingSlot.SlotType.VIP);
        long standard = slotRepository.countBySlotType(ParkingSlot.SlotType.STANDARD);
        long compact = slotRepository.countBySlotType(ParkingSlot.SlotType.COMPACT);

        long vipOccupied = slotRepository.countBySlotTypeAndIsOccupied(ParkingSlot.SlotType.VIP, true);
        long standardOccupied = slotRepository.countBySlotTypeAndIsOccupied(ParkingSlot.SlotType.STANDARD, true);
        long compactOccupied = slotRepository.countBySlotTypeAndIsOccupied(ParkingSlot.SlotType.COMPACT, true);

        long active = recordRepository.countByStatus(ParkingRecord.RecordStatus.ACTIVE);

        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
        long completedToday = recordRepository.countCompletedToday(startOfDay);
        BigDecimal revenueToday = recordRepository.sumRevenueToday(startOfDay);

        double occupancyRate = total > 0 ? (double) occupied / total * 100 : 0;

        return new ParkingStatsDTO(total, occupied, available,
                vip, standard, compact,
                vipOccupied, standardOccupied, compactOccupied,
                active, completedToday, revenueToday,
                Math.round(occupancyRate * 10.0) / 10.0);
    }

    // ──────────────────────────────────────────────
    //  HELPERS
    // ──────────────────────────────────────────────

    private String generateTicketNumber() {
        return "PKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private double getRateForSlotType(ParkingSlot.SlotType type) {
        return switch (type) {
            case VIP -> hourlyRate * 2.0;
            case STANDARD -> hourlyRate;
            case COMPACT -> hourlyRate * 0.75;
        };
    }

    public double getHourlyRate() {
        return hourlyRate;
    }
}
