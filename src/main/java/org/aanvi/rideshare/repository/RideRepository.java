package org.aanvi.rideshare.repository;

import org.aanvi.rideshare.model.Ride;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RideRepository extends MongoRepository<Ride, String> {
    List<Ride> findByPassengerUsername(String username);
    List<Ride> findByDriverUsername(String username);
    List<Ride> findByStatus(String status);
}