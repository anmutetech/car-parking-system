package com.parking.system.repository;

import com.parking.system.model.ParkingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

    List<ParkingSlot> findBySlotTypeAndIsOccupied(ParkingSlot.SlotType slotType, boolean isOccupied);

    List<ParkingSlot> findByIsOccupied(boolean isOccupied);

    Optional<ParkingSlot> findBySlotNumber(String slotNumber);

    long countBySlotType(ParkingSlot.SlotType slotType);

    long countBySlotTypeAndIsOccupied(ParkingSlot.SlotType slotType, boolean isOccupied);

    long countByIsOccupied(boolean isOccupied);

    @Query("SELECT s FROM ParkingSlot s WHERE s.slotType = :slotType AND s.isOccupied = false ORDER BY s.floorLevel ASC, s.slotNumber ASC")
    List<ParkingSlot> findFirstAvailableByType(ParkingSlot.SlotType slotType);

    List<ParkingSlot> findAllByOrderBySlotTypeAscSlotNumberAsc();
}
