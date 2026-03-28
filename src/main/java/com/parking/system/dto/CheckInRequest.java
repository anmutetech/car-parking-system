package com.parking.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckInRequest {

    @NotBlank(message = "License plate is required")
    private String licensePlate;

    private String driverName;

    private String vehicleType;

    @NotNull(message = "Slot type is required")
    private String slotType;

    private Integer preferredFloor;
}
