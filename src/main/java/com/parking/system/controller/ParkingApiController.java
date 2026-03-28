package com.parking.system.controller;

import com.parking.system.dto.CheckInRequest;
import com.parking.system.dto.ParkingStatsDTO;
import com.parking.system.model.ParkingRecord;
import com.parking.system.model.ParkingSlot;
import com.parking.system.service.ParkingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parking")
@RequiredArgsConstructor
public class ParkingApiController {

    private final ParkingService parkingService;

    // ── Check In ──────────────────────────────────

    @PostMapping("/check-in")
    public ResponseEntity<ParkingRecord> checkIn(@Valid @RequestBody CheckInRequest request) {
        ParkingRecord record = parkingService.checkIn(request);
        return ResponseEntity.ok(record);
    }

    // ── Check Out ─────────────────────────────────

    @PostMapping("/check-out/{ticketNumber}")
    public ResponseEntity<ParkingRecord> checkOut(@PathVariable String ticketNumber) {
        ParkingRecord record = parkingService.checkOut(ticketNumber);
        return ResponseEntity.ok(record);
    }

    // ── Ticket Lookup ─────────────────────────────

    @GetMapping("/ticket/{ticketNumber}")
    public ResponseEntity<ParkingRecord> getTicket(@PathVariable String ticketNumber) {
        return ResponseEntity.ok(parkingService.findByTicket(ticketNumber));
    }

    // ── Active Records ────────────────────────────

    @GetMapping("/active")
    public ResponseEntity<List<ParkingRecord>> getActiveRecords() {
        return ResponseEntity.ok(parkingService.getActiveRecords());
    }

    // ── All Records ───────────────────────────────

    @GetMapping("/records")
    public ResponseEntity<List<ParkingRecord>> getAllRecords() {
        return ResponseEntity.ok(parkingService.getAllRecords());
    }

    // ── Search by Plate ───────────────────────────

    @GetMapping("/search")
    public ResponseEntity<List<ParkingRecord>> search(@RequestParam String plate) {
        return ResponseEntity.ok(parkingService.searchByLicensePlate(plate));
    }

    // ── Slots ─────────────────────────────────────

    @GetMapping("/slots")
    public ResponseEntity<List<ParkingSlot>> getAllSlots() {
        return ResponseEntity.ok(parkingService.getAllSlots());
    }

    @GetMapping("/slots/available/{type}")
    public ResponseEntity<List<ParkingSlot>> getAvailableSlots(@PathVariable String type) {
        return ResponseEntity.ok(parkingService.getAvailableSlots(type));
    }

    // ── Stats ─────────────────────────────────────

    @GetMapping("/stats")
    public ResponseEntity<ParkingStatsDTO> getStats() {
        return ResponseEntity.ok(parkingService.getStats());
    }
}
