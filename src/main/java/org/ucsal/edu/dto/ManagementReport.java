package org.ucsal.edu.dto;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record ManagementReport(String title, OffsetDateTime generatedAt, String semester, OccupancyReport occupancy, ReservationHistoryReport reservations) {

}