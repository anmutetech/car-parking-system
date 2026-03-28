package com.parking.system.controller;

import com.parking.system.service.ParkingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final ParkingService parkingService;

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("stats", parkingService.getStats());
        model.addAttribute("activeRecords", parkingService.getActiveRecords());
        model.addAttribute("hourlyRate", parkingService.getHourlyRate());
        return "dashboard";
    }

    @GetMapping("/check-in")
    public String checkInPage(Model model) {
        model.addAttribute("stats", parkingService.getStats());
        return "check-in";
    }

    @GetMapping("/check-out")
    public String checkOutPage() {
        return "check-out";
    }

    @GetMapping("/records")
    public String recordsPage(Model model) {
        model.addAttribute("records", parkingService.getAllRecords());
        return "records";
    }

    @GetMapping("/slots")
    public String slotsPage(Model model) {
        model.addAttribute("slots", parkingService.getAllSlots());
        return "slots";
    }
}
