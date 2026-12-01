package org.ucsal.edu.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.ucsal.edu.dto.RoomDto;

@Component
public class SpaceClient {

    private final RestClient http;

    public SpaceClient(@Qualifier("spaceRestClient") RestClient http) {
        this.http = http;
    }

    public List<RoomDto> rooms() {

        List<RoomDto> rooms = Remote.call("space-service", () -> http.get()
                .uri("/api/rooms")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                }));

        return rooms == null ? List.of() : rooms;

    }

}