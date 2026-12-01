package org.ucsal.edu.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record ReservationHistoryReport(String title, OffsetDateTime generatedAt, String semester, String statusFilter, int totalRequests, int totalItems, int allocatedItems, Map<String, Long> byStatus, List<Map<String, Object>> requests) {

}