package org.ucsal.edu.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.ucsal.edu.dto.ClassDto;

@Component
public class SchedulingClient {

    private final RestClient http;

    public SchedulingClient(@Qualifier("schedulingRestClient") RestClient http) {
        this.http = http;
    }

    public List<ClassDto> classes(String semester) {

        List<ClassDto> classes = Remote.call("scheduling-service", () -> http.get()
                .uri(uri -> uri.path("/api/classes").queryParam("semester", semester).build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                }));

        return classes == null ? List.of() : classes;
    }

}