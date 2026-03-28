package com.parking.system.repository;

import com.parking.system.model.ParkingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingRecordRepository extends JpaRepository<ParkingRecord, Long> {

    Optional<ParkingRecord> findByTicketNumber(String ticketNumber);

    Optional<ParkingRecord> findByLicensePlateAndStatus(String licensePlate, ParkingRecord.RecordStatus status);

    List<ParkingRecord> findByStatus(ParkingRecord.RecordStatus status);

    List<ParkingRecord> findByStatusOrderByCheckInTimeDesc(ParkingRecord.RecordStatus status);

    List<ParkingRecord> findAllByOrderByCheckInTimeDesc();

    long countByStatus(ParkingRecord.RecordStatus status);

    @Query("SELECT COUNT(r) FROM ParkingRecord r WHERE r.status = 'COMPLETED' AND r.checkOutTime >= :startOfDay")
    long countCompletedToday(@Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT COALESCE(SUM(r.totalFee), 0) FROM ParkingRecord r WHERE r.status = 'COMPLETED' AND r.checkOutTime >= :startOfDay")
    BigDecimal sumRevenueToday(@Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT r FROM ParkingRecord r WHERE r.licensePlate LIKE %:plate% ORDER BY r.checkInTime DESC")
    List<ParkingRecord> searchByLicensePlate(@Param("plate") String plate);
}
