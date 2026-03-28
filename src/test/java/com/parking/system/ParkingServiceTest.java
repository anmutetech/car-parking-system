package com.parking.system;

import com.parking.system.dto.CheckInRequest;
import com.parking.system.exception.ParkingException;
import com.parking.system.model.ParkingRecord;
import com.parking.system.model.ParkingSlot;
import com.parking.system.repository.ParkingRecordRepository;
import com.parking.system.repository.ParkingSlotRepository;
import com.parking.system.service.ParkingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ParkingServiceTest {

    @Autowired
    private ParkingService parkingService;

    @Autowired
    private ParkingSlotRepository slotRepository;

    @Autowired
    private ParkingRecordRepository recordRepository;

    private ParkingSlot testSlot;

    @BeforeEach
    void setUp() {
        recordRepository.deleteAll();
        slotRepository.deleteAll();

        testSlot = new ParkingSlot();
        testSlot.setSlotNumber("T-01");
        testSlot.setSlotType(ParkingSlot.SlotType.STANDARD);
        testSlot.setOccupied(false);
        testSlot.setFloorLevel(1);
        slotRepository.save(testSlot);
    }

    @Test
    void checkIn_ShouldCreateRecord() {
        CheckInRequest req = new CheckInRequest();
        req.setLicensePlate("ABC-001");
        req.setDriverName("Test Driver");
        req.setSlotType("STANDARD");
        req.setVehicleType("Sedan");

        ParkingRecord record = parkingService.checkIn(req);

        assertThat(record.getTicketNumber()).startsWith("PKT-");
        assertThat(record.getLicensePlate()).isEqualTo("ABC-001");
        assertThat(record.getStatus()).isEqualTo(ParkingRecord.RecordStatus.ACTIVE);
        assertThat(record.getParkingSlot().isOccupied()).isTrue();
    }

    @Test
    void checkIn_ShouldFailForDuplicatePlate() {
        CheckInRequest req = new CheckInRequest();
        req.setLicensePlate("DUP-001");
        req.setSlotType("STANDARD");

        parkingService.checkIn(req);

        assertThatThrownBy(() -> parkingService.checkIn(req))
                .isInstanceOf(ParkingException.class)
                .hasMessageContaining("already parked");
    }

    @Test
    void checkIn_ShouldFailWhenNoSlotsAvailable() {
        CheckInRequest req = new CheckInRequest();
        req.setLicensePlate("FIRST-001");
        req.setSlotType("STANDARD");
        parkingService.checkIn(req);

        // Now slot is taken — second check-in should fail
        CheckInRequest req2 = new CheckInRequest();
        req2.setLicensePlate("SECOND-002");
        req2.setSlotType("STANDARD");

        assertThatThrownBy(() -> parkingService.checkIn(req2))
                .isInstanceOf(ParkingException.class)
                .hasMessageContaining("No available");
    }

    @Test
    void checkOut_ShouldComputeFeeAndFreeSlot() {
        CheckInRequest req = new CheckInRequest();
        req.setLicensePlate("FEE-001");
        req.setSlotType("STANDARD");
        ParkingRecord checkedIn = parkingService.checkIn(req);

        ParkingRecord result = parkingService.checkOut(checkedIn.getTicketNumber());

        assertThat(result.getStatus()).isEqualTo(ParkingRecord.RecordStatus.COMPLETED);
        assertThat(result.getTotalFee()).isNotNull().isPositive();
        assertThat(result.getParkingSlot().isOccupied()).isFalse();
    }

    @Test
    void checkOut_ShouldFailForAlreadyCheckedOut() {
        CheckInRequest req = new CheckInRequest();
        req.setLicensePlate("DONE-001");
        req.setSlotType("STANDARD");
        ParkingRecord checkedIn = parkingService.checkIn(req);

        parkingService.checkOut(checkedIn.getTicketNumber());

        assertThatThrownBy(() -> parkingService.checkOut(checkedIn.getTicketNumber()))
                .isInstanceOf(ParkingException.class)
                .hasMessageContaining("already been checked out");
    }

    @Test
    void getStats_ShouldReturnCorrectCounts() {
        var stats = parkingService.getStats();
        assertThat(stats.getTotalSlots()).isEqualTo(1);
        assertThat(stats.getAvailableSlots()).isEqualTo(1);
        assertThat(stats.getOccupiedSlots()).isEqualTo(0);
    }
}
