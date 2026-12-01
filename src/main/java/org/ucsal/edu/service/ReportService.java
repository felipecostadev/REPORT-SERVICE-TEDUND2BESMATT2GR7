package org.ucsal.edu.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.ucsal.edu.client.RequestClient;
import org.ucsal.edu.client.SchedulingClient;
import org.ucsal.edu.client.SpaceClient;
import org.ucsal.edu.dto.ManagementReport;
import org.ucsal.edu.dto.OccupancyReport;
import org.ucsal.edu.dto.ReservationHistoryReport;
import org.ucsal.edu.dto.RoomOccupancy;

@Service
public class ReportService {

    private static final Pattern SEMESTER = Pattern.compile("^20[0-9]{2}\\.[12]$");
    private static final Set<String> SPACE_TYPES = Set.of("SALA", "LABORATORIO", "AUDITORIO");

    private final SpaceClient space;
    private final SchedulingClient scheduling;
    private final RequestClient requests;
    private final OccupancyCalculator.Window window;

    public ReportService(SpaceClient space, SchedulingClient scheduling, RequestClient requests, @Value("${report.occupancy.open-time:07:00}") String open, @Value("${report.occupancy.close-time:22:00}") String close, @Value("${report.occupancy.days:1,2,3,4,5,6}") String days) {
        this.space = space;
        this.scheduling = scheduling;
        this.requests = requests;
        this.window = buildWindow(open, close, days);
    }

    private static OccupancyCalculator.Window buildWindow(String open, String close, String days) {

        final var o = LocalTime.parse(open.trim());
        final var c = LocalTime.parse(close.trim());

        if (!c.isAfter(o))
            throw new IllegalStateException("report.occupancy.close-time deve ser posterior a open-time.");

        final var set = new TreeSet<Integer>();

        for (final var day : days.split(",")) {

            if (day.isBlank())
                continue;

             final var number = Integer.parseInt(day.trim());

            if (number < 1 || number > 7)
                throw new IllegalStateException("report.occupancy.days aceita valores de 1 a 7.");

            set.add(number);
        }

        if (set.isEmpty())
            throw new IllegalStateException("report.occupancy.days não pode ser vazio.");

        return new OccupancyCalculator.Window(o, c, set);

    }

    public static String defaultSemester() {
        final var d = LocalDate.now(ZoneId.of("America/Bahia"));
        return d.getMonthValue() <= 6 ? d.getYear() + ".2" : (d.getYear() + 1) + ".1";
    }

    private static String semester(String value) {
        if (value == null || value.isBlank())
            return defaultSemester();

        final var s = value.trim();

        if (!SEMESTER.matcher(s).matches())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Semestre inválido. Use, por exemplo, 2027.1.");

        return s;
    }

    private static String spaceType(String value) {

        if (value == null || value.isBlank())
            return null;

        final var type = value.trim().toUpperCase();

        if (!SPACE_TYPES.contains(type))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de espaço inválido.");

        return type;

    }

    public OccupancyReport roomOccupancy(String semesterParam, String spaceTypeParam) {

        final var sem = semester(semesterParam);
        final var type = spaceType(spaceTypeParam);

        final var rooms = space.rooms().stream()
                .filter(r -> Boolean.TRUE.equals(r.active()))
                .filter(r -> type == null || type.equals(r.spaceType()))
                .toList();

        final var classes = scheduling.classes(sem).stream()
                .filter(c -> sem.equals(c.semester()))
                .toList();

        final var items = OccupancyCalculator.compute(rooms, classes, window);

        final var occupied = items.stream().mapToDouble(RoomOccupancy::occupiedHours).sum();
        final var available = items.stream().mapToDouble(RoomOccupancy::availableHours).sum();
        final var rate = available == 0 ? 0 : OccupancyCalculator.round(occupied / available * 100);

        return new OccupancyReport("Taxa de ocupação de salas", OffsetDateTime.now(), sem, window.describe(), items.size(), rate, items);

    }

    public ReservationHistoryReport reservationHistory(String semesterParam, String status, boolean includeHistory) {

        final var sem = semester(semesterParam);
        final var filter = status == null || status.isBlank() ? null : status.trim();

        final var selected = requests.requests().stream()
                .filter(r -> sem.equals(String.valueOf(r.get("semester"))))
                .filter(r -> filter == null || filter.equals(r.get("status")))
                .toList();

        final var rows = new ArrayList<Map<String, Object>>();

        var totalItems = 0;
        var allocated = 0;

        for (final var r : selected) {

            final var row = new LinkedHashMap<>(r);

            if (r.get("items") instanceof List<?> list) {

                for (final var o : list) {
                    totalItems++;

                    if (o instanceof Map<?, ?> m && m.get("class_id") != null)
                        allocated++;
                }

            }

            if (includeHistory && r.get("id") instanceof Number id)
                row.put("history", requests.history(id.longValue()));

            rows.add(row);

        }

        final var byStatus = selected.stream().collect(Collectors.groupingBy(r -> String.valueOf(r.get("status")), LinkedHashMap::new, Collectors.counting()));

        return new ReservationHistoryReport("Histórico de reservas", OffsetDateTime.now(), sem, filter, rows.size(), totalItems, allocated, byStatus, rows);

    }

    public ManagementReport management(String semesterParam) {
        final var sem = semester(semesterParam);
        return new ManagementReport("Relatório gerencial consolidado", OffsetDateTime.now(), sem, roomOccupancy(sem, null), reservationHistory(sem, null, false));
    }

}