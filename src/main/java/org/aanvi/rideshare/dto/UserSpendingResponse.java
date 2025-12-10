package org.aanvi.rideshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSpendingResponse {
    private Double totalSpent;
    private Long totalCompletedRides;
}