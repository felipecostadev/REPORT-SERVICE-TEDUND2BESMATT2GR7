package org.ucsal.edu.client;

import java.util.function.Supplier;

import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

public final class Remote {

    public static <T> T call(String service, Supplier<T> action) {

        try {
            return action.get();
        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, service + " respondeu com HTTP " + e.getStatusCode().value() + ".");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, service + " indisponível no momento.");
        }

    }

}