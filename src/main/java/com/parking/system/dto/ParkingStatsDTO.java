package com.parking.system.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParkingStatsDTO {
    private long totalSlots;
    private long occupiedSlots;
    private long availableSlots;
    private long vipSlots;
    private long standardSlots;
    private long compactSlots;
    private long vipOccupied;
    private long standardOccupied;
    private long compactOccupied;
    private long activeRecords;
    private long completedToday;
    private BigDecimal revenueToday;
    private double occupancyRate;
}
