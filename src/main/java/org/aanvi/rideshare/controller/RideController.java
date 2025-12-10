package org.aanvi.rideshare.controller;

import org.aanvi.rideshare.model.Ride;
import org.aanvi.rideshare.service.RideService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/rides")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    // Basic CRUD operations
    @PostMapping
    public ResponseEntity<Ride> createRide(@AuthenticationPrincipal UserDetails user,
                                           @RequestBody Ride ride) {
        Ride createdRide = rideService.createRide(user.getUsername(), ride);
        return ResponseEntity.ok(createdRide);
    }

    @PostMapping("/accept/{id}")
    public ResponseEntity<Ride> acceptRide(@AuthenticationPrincipal UserDetails driver,
                                           @PathVariable String id) {
        Ride ride = rideService.acceptRide(id, driver.getUsername());
        return ResponseEntity.ok(ride);
    }

    @PostMapping("/complete/{id}")
    public ResponseEntity<Ride> completeRide(@PathVariable String id) {
        Ride ride = rideService.completeRide(id);
        return ResponseEntity.ok(ride);
    }

    // API 1: Search by keyword (pickup OR drop)
    @GetMapping("/search")
    public ResponseEntity<List<Ride>> searchRides(@RequestParam String text) {
        List<Ride> rides = rideService.searchRides(text);
        return ResponseEntity.ok(rides);
    }

    // API 2: Filter by distance range
    @GetMapping("/filter-distance")
    public ResponseEntity<List<Ride>> filterByDistance(@RequestParam Double min,
                                                       @RequestParam Double max) {
        List<Ride> rides = rideService.filterByDistance(min, max);
        return ResponseEntity.ok(rides);
    }

    // API 3: Filter by date range
    @GetMapping("/filter-date-range")
    public ResponseEntity<List<Ride>> filterByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        List<Ride> rides = rideService.filterByDateRange(start, end);
        return ResponseEntity.ok(rides);
    }

    // API 4: Sort by fare
    @GetMapping("/sort")
    public ResponseEntity<List<Ride>> sortByFare(@RequestParam(defaultValue = "asc") String order) {
        List<Ride> rides = rideService.sortByFare(order);
        return ResponseEntity.ok(rides);
    }

    // API 5: Get all rides for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Ride>> getRidesByUser(@PathVariable String userId) {
        List<Ride> rides = rideService.getRidesByUser(userId);
        return ResponseEntity.ok(rides);
    }

    // API 6: Get rides for user by status
    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<List<Ride>> getRidesByUserAndStatus(@PathVariable String userId,
                                                              @PathVariable String status) {
        List<Ride> rides = rideService.getRidesByUserAndStatus(userId, status);
        return ResponseEntity.ok(rides);
    }

    // API 7: Get driver's active rides
    @GetMapping("/driver/{driverId}/active-rides")
    public ResponseEntity<List<Ride>> getDriverActiveRides(@PathVariable String driverId) {
        List<Ride> rides = rideService.getDriverActiveRides(driverId);
        return ResponseEntity.ok(rides);
    }

    // API 8: Filter by status + keyword
    @GetMapping("/filter-status")
    public ResponseEntity<List<Ride>> filterByStatusAndKeyword(@RequestParam String status,
                                                               @RequestParam String search) {
        List<Ride> rides = rideService.filterByStatusAndKeyword(status, search);
        return ResponseEntity.ok(rides);
    }

    // API 9: Advanced search with pagination
    @GetMapping("/advanced-search")
    public ResponseEntity<List<Ride>> advancedSearch(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "fare") String sort,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<Ride> rides = rideService.advancedSearch(search, status, sort, order, page, size);
        return ResponseEntity.ok(rides);
    }

    // API 14: Get rides by specific date
    @GetMapping("/date/{date}")
    public ResponseEntity<List<Ride>> getRidesByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Ride> rides = rideService.getRidesByDate(date);
        return ResponseEntity.ok(rides);
    }
}