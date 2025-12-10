package org.aanvi.rideshare.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "rides")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ride {

    @Id
    private String id;

    private String passengerUsername;

    private String driverUsername;

    private String pickupLocation;

    private String dropLocation;

    private Double fare;

    private Double distanceKm;

    private String status;  // REQUESTED, ACCEPTED, COMPLETED, CANCELLED

    private LocalDateTime createdDate;

    private LocalDateTime completedDate;
}