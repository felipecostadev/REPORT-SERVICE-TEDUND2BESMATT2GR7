package org.ucsal.edu.dto;

import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record OccupancyReport(String title, OffsetDateTime generatedAt, String semester, String window, int totalRooms, double overallOccupancyRate, List<RoomOccupancy> rooms) {

}