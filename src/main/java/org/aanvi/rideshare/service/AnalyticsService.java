package org.aanvi.rideshare.service;

import org.aanvi.rideshare.dto.DriverSummaryResponse;
import org.aanvi.rideshare.dto.RidesPerDayResponse;
import org.aanvi.rideshare.dto.StatusSummaryResponse;
import org.aanvi.rideshare.dto.UserSpendingResponse;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.aggregation.SortOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
public class AnalyticsService {

    private final MongoTemplate mongoTemplate;

    public AnalyticsService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    // Existing method
    public Double totalEarnings(String driverUsername) {
        MatchOperation matchStage = match(
                Criteria.where("driverUsername").is(driverUsername)
                        .and("status").is("COMPLETED")
        );

        GroupOperation groupStage = group().sum("fare").as("total");

        Aggregation aggregation = newAggregation(matchStage, groupStage);

        Document result = mongoTemplate.aggregate(aggregation, "rides", Document.class)
                .getUniqueMappedResult();

        return result != null ? result.getDouble("total") : 0.0;
    }

    // API 10: Rides per day
    public List<RidesPerDayResponse> getRidesPerDay() {
        ProjectionOperation projectDate = project()
                .and("createdDate").extractYear().as("year")
                .and("createdDate").extractMonth().as("month")
                .and("createdDate").extractDayOfMonth().as("day");

        GroupOperation groupByDate = group("year", "month", "day")
                .count().as("count");

        SortOperation sortByDate = sort(Sort.Direction.DESC, "_id");

        Aggregation aggregation = newAggregation(projectDate, groupByDate, sortByDate);

        AggregationResults<Document> results = mongoTemplate.aggregate(
                aggregation, "rides", Document.class);

        return results.getMappedResults().stream()
                .map(doc -> {
                    Document id = (Document) doc.get("_id");
                    LocalDate date = LocalDate.of(
                            id.getInteger("year"),
                            id.getInteger("month"),
                            id.getInteger("day")
                    );
                    return new RidesPerDayResponse(date, doc.getLong("count"));
                })
                .collect(Collectors.toList());
    }

    // API 11: Driver summary
    public DriverSummaryResponse getDriverSummary(String driverId) {
        MatchOperation matchDriver = match(Criteria.where("driverUsername").is(driverId));

        GroupOperation groupStats = group()
                .count().as("totalRides")
                .sum(Aggregation.cond(
                        Criteria.where("status").is("COMPLETED"), 1, 0))
                .as("completedRides")
                .sum(Aggregation.cond(
                        Criteria.where("status").is("CANCELLED"), 1, 0))
                .as("cancelledRides")
                .avg("distanceKm").as("avgDistance")
                .sum("fare").as("totalFare");

        Aggregation aggregation = newAggregation(matchDriver, groupStats);

        Document result = mongoTemplate.aggregate(aggregation, "rides", Document.class)
                .getUniqueMappedResult();

        if (result == null) {
            return new DriverSummaryResponse(0L, 0L, 0L, 0.0, 0.0);
        }

        return new DriverSummaryResponse(
                result.getLong("totalRides"),
                result.getLong("completedRides"),
                result.getLong("cancelledRides"),
                result.getDouble("avgDistance"),
                result.getDouble("totalFare")
        );
    }

    // API 12: User spending
    public UserSpendingResponse getUserSpending(String userId) {
        MatchOperation matchUser = match(
                Criteria.where("passengerUsername").is(userId)
                        .and("status").is("COMPLETED")
        );

        GroupOperation groupStats = group()
                .sum("fare").as("totalSpent")
                .count().as("totalCompletedRides");

        Aggregation aggregation = newAggregation(matchUser, groupStats);

        Document result = mongoTemplate.aggregate(aggregation, "rides", Document.class)
                .getUniqueMappedResult();

        if (result == null) {
            return new UserSpendingResponse(0.0, 0L);
        }

        return new UserSpendingResponse(
                result.getDouble("totalSpent"),
                result.getLong("totalCompletedRides")
        );
    }

    // API 13: Status summary
    public List<StatusSummaryResponse> getStatusSummary() {
        GroupOperation groupByStatus = group("status").count().as("count");

        Aggregation aggregation = newAggregation(groupByStatus);

        AggregationResults<Document> results = mongoTemplate.aggregate(
                aggregation, "rides", Document.class);

        return results.getMappedResults().stream()
                .map(doc -> new StatusSummaryResponse(
                        doc.getString("_id"),
                        doc.getLong("count")
                ))
                .collect(Collectors.toList());
    }
}