package org.ucsal.edu.service;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.ucsal.edu.dto.ClassDto;
import org.ucsal.edu.dto.RoomDto;
import org.ucsal.edu.dto.RoomOccupancy;

public final class OccupancyCalculator {

    public record Window(LocalTime open, LocalTime close, Set<Integer> days) {

        public long availableMinutesPerRoom() {
            return (long) days.size() * Duration.between(open, close).toMinutes();
        }

        public String describe() {
            return open + "–" + close + ", dias " + days;
        }

    }

    public static List<RoomOccupancy> compute(List<RoomDto> rooms, List<ClassDto> classes, Window window) {

        Map<Long, List<ClassDto>> byRoom = classes.stream()
                .filter(c -> c.roomId() != null)
                .collect(Collectors.groupingBy(ClassDto::roomId));

        final var available = window.availableMinutesPerRoom();

        final var result = new ArrayList<RoomOccupancy>();

        for (final var room : rooms) {

            final var roomClasses = byRoom.getOrDefault(room.id(), List.of());

            var occupied = 0L;
            var seatsOffered = 0;
            var seatsFilled = 0;

            for (final var classDto : roomClasses) {

                occupied += overlapMinutes(classDto, window);
                seatsOffered += classDto.capacity() == null ? 0 : classDto.capacity();
                seatsFilled += classDto.occupied() == null ? 0 : classDto.occupied();

            }

            final var rate = available == 0 ? 0 : (double) occupied / available * 100;

            result.add(new RoomOccupancy(room.id(), room.name(), room.spaceType(), room.capacity(),
                    roomClasses.size(), round(occupied / 60.0), round(available / 60.0), round(rate),
                    seatsOffered, seatsFilled));
        }

        return result;

    }

    public static long overlapMinutes(ClassDto classDto, Window window) {

        if (classDto.dayOfWeek() == null || classDto.startTime() == null || classDto.endTime() == null)
            return 0;

        if (!window.days().contains(classDto.dayOfWeek()))
            return 0;

        final var start = classDto.startTime().isBefore(window.open()) ? window.open() : classDto.startTime();
        final var end = classDto.endTime().isAfter(window.close()) ? window.close() : classDto.endTime();

        return end.isAfter(start) ? Duration.between(start, end).toMinutes() : 0;

    }

    public static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

}