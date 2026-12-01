package org.ucsal.edu.dto;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record ClassDto(Long id, Long disciplineId, Long teacherId, Long roomId, String semester, Integer dayOfWeek, LocalTime startTime, LocalTime endTime, Integer capacity, Integer occupied) {

}