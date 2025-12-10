package org.aanvi.rideshare.service;

import org.aanvi.rideshare.model.Ride;
import org.aanvi.rideshare.repository.RideRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class RideService {

    private final RideRepository rideRepository;
    private final MongoTemplate mongoTemplate;

    public RideService(RideRepository rideRepository, MongoTemplate mongoTemplate) {
        this.rideRepository = rideRepository;
        this.mongoTemplate = mongoTemplate;
    }

    // Existing methods
    public Ride createRide(String passengerUsername, Ride ride) {
        ride.setPassengerUsername(passengerUsername);
        ride.setStatus("REQUESTED");
        ride.setCreatedDate(LocalDateTime.now());
        return rideRepository.save(ride);
    }

    @Transactional
    public Ride acceptRide(String rideId, String driverUsername) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RuntimeException("Ride not found"));

        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new RuntimeException("Ride is not available");
        }

        ride.setDriverUsername(driverUsername);
        ride.setStatus("ACCEPTED");
        return rideRepository.save(ride);
    }

    public Ride completeRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RuntimeException("Ride not found"));

        ride.setStatus("COMPLETED");
        ride.setCompletedDate(LocalDateTime.now());
        return rideRepository.save(ride);
    }

    // API 1: Search by pickup OR drop location
    public List<Ride> searchRides(String text) {
        Criteria criteria = new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(text, "i"),
                Criteria.where("dropLocation").regex(text, "i")
        );
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 2: Filter by distance range
    public List<Ride> filterByDistance(Double min, Double max) {
        Criteria criteria = Criteria.where("distanceKm").gte(min).lte(max);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 3: Filter by date range
    public List<Ride> filterByDateRange(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        Criteria criteria = Criteria.where("createdDate").gte(startDateTime).lte(endDateTime);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 4: Sort by fare
    public List<Ride> sortByFare(String order) {
        Sort.Direction direction = order.equalsIgnoreCase("asc") ?
                Sort.Direction.ASC : Sort.Direction.DESC;
        Query query = new Query();
        query.with(Sort.by(direction, "fare"));
        return mongoTemplate.find(query, Ride.class);
    }

    // API 5: Get all rides for a user
    public List<Ride> getRidesByUser(String username) {
        Criteria criteria = Criteria.where("passengerUsername").is(username);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 6: Get rides for user by status
    public List<Ride> getRidesByUserAndStatus(String username, String status) {
        Criteria criteria = Criteria.where("passengerUsername").is(username)
                .and("status").is(status);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 7: Get driver's active rides
    public List<Ride> getDriverActiveRides(String driverUsername) {
        Criteria criteria = Criteria.where("driverUsername").is(driverUsername)
                .and("status").is("ACCEPTED");
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 8: Filter by status + keyword search
    public List<Ride> filterByStatusAndKeyword(String status, String search) {
        Criteria statusCriteria = Criteria.where("status").is(status);
        Criteria searchCriteria = new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(search, "i"),
                Criteria.where("dropLocation").regex(search, "i")
        );

        Criteria finalCriteria = new Criteria().andOperator(statusCriteria, searchCriteria);
        Query query = new Query(finalCriteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 9: Advanced search with pagination
    public List<Ride> advancedSearch(String search, String status, String sortBy,
                                     String order, int page, int size) {
        Criteria criteria = new Criteria();

        // Add search criteria
        if (search != null && !search.isEmpty()) {
            Criteria searchCriteria = new Criteria().orOperator(
                    Criteria.where("pickupLocation").regex(search, "i"),
                    Criteria.where("dropLocation").regex(search, "i")
            );
            criteria = criteria.andOperator(searchCriteria);
        }

        // Add status filter
        if (status != null && !status.isEmpty()) {
            criteria = criteria.and("status").is(status);
        }

        Query query = new Query(criteria);

        // Add sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort.Direction direction = order.equalsIgnoreCase("asc") ?
                    Sort.Direction.ASC : Sort.Direction.DESC;
            query.with(Sort.by(direction, sortBy));
        }

        // Add pagination
        Pageable pageable = PageRequest.of(page, size);
        query.with(pageable);

        return mongoTemplate.find(query, Ride.class);
    }

    // API 14: Get rides by specific date
    public List<Ride> getRidesByDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        Criteria criteria = Criteria.where("createdDate").gte(startOfDay).lte(endOfDay);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }
}