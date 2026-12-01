package org.ucsal.edu.client;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RequestClient {

    private final RestClient http;

    public RequestClient(@Qualifier("requestRestClient") RestClient http) {
        this.http = http;
    }

    public List<Map<String, Object>> requests() {

        List<Map<String, Object>> list = Remote.call("request-service", () -> http.get().uri("/api/requests")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                }));

        return list == null ? List.of() : list;
    }

    public List<Map<String, Object>> history(long requestId) {

        List<Map<String, Object>> list = Remote.call("request-service", () -> http.get()
                .uri("/api/requests/{id}/history", requestId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                }));

        return list == null ? List.of() : list;
    }

}