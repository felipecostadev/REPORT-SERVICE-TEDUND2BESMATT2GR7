package org.ucsal.edu.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.ucsal.edu.dto.ManagementReport;
import org.ucsal.edu.dto.OccupancyReport;
import org.ucsal.edu.dto.ReservationHistoryReport;
import org.ucsal.edu.service.ReportService;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/room-occupancy")
    public OccupancyReport roomOccupancy(@RequestParam(required = false) String semester, @RequestParam(required = false) String spaceType) {
        return service.roomOccupancy(semester, spaceType);
    }

    @GetMapping("/reservation-history")
    public ReservationHistoryReport reservationHistory(@RequestParam(required = false) String semester, @RequestParam(required = false) String status, @RequestParam(defaultValue = "false") boolean includeHistory) {
        return service.reservationHistory(semester, status, includeHistory);
    }

    @GetMapping("/management")
    public ManagementReport management(@RequestParam(required = false) String semester) {
        return service.management(semester);
    }

}