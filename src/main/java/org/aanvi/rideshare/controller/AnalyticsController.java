package org.aanvi.rideshare.controller;

import org.aanvi.rideshare.dto.DriverSummaryResponse;
import org.aanvi.rideshare.dto.RidesPerDayResponse;
import org.aanvi.rideshare.dto.StatusSummaryResponse;
import org.aanvi.rideshare.dto.UserSpendingResponse;
import org.aanvi.rideshare.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    // API 10: Rides per day
    @GetMapping("/rides-per-day")
    public ResponseEntity<List<RidesPerDayResponse>> getRidesPerDay() {
        List<RidesPerDayResponse> response = analyticsService.getRidesPerDay();
        return ResponseEntity.ok(response);
    }

    // API 11: Driver summary
    @GetMapping("/driver/{driverId}/summary")
    public ResponseEntity<DriverSummaryResponse> getDriverSummary(@PathVariable String driverId) {
        DriverSummaryResponse response = analyticsService.getDriverSummary(driverId);
        return ResponseEntity.ok(response);
    }

    // API 12: User spending
    @GetMapping("/user/{userId}/spending")
    public ResponseEntity<UserSpendingResponse> getUserSpending(@PathVariable String userId) {
        UserSpendingResponse response = analyticsService.getUserSpending(userId);
        return ResponseEntity.ok(response);
    }

    // API 13: Status summary
    @GetMapping("/status-summary")
    public ResponseEntity<List<StatusSummaryResponse>> getStatusSummary() {
        List<StatusSummaryResponse> response = analyticsService.getStatusSummary();
        return ResponseEntity.ok(response);
    }

    // Original earnings endpoint
    @GetMapping("/driver/{driver}/earnings")
    public ResponseEntity<Double> getDriverEarnings(@PathVariable String driver) {
        Double earnings = analyticsService.totalEarnings(driver);
        return ResponseEntity.ok(earnings);
    }
}