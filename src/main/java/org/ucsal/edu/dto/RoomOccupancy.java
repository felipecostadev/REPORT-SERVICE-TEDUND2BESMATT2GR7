package org.ucsal.edu.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record RoomOccupancy(Long roomId, String roomName, String spaceType, Integer capacity, int classCount, double occupiedHours, double availableHours, double occupancyRate, int seatsOffered, int seatsFilled) {

}