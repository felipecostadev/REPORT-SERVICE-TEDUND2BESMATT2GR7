package org.ucsal.edu.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class ClientsConfig {

    @Bean
    @LoadBalanced
    RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder().requestInterceptor(propagateAuthorization());
    }

    @Bean
    RestClient schedulingRestClient(RestClient.Builder builder, @Value("${report.services.scheduling:scheduling-service}") String name) {
        return builder.clone().baseUrl("http://" + name).build();
    }

    @Bean
    RestClient spaceRestClient(RestClient.Builder builder, @Value("${report.services.space:space-service}") String name) {
        return builder.clone().baseUrl("http://" + name).build();
    }

    @Bean
    RestClient requestRestClient(RestClient.Builder builder, @Value("${report.services.request:request-service}") String name) {
        return builder.clone().baseUrl("http://" + name).build();
    }

    private static ClientHttpRequestInterceptor propagateAuthorization() {

        return (request, body, execution) -> {

            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {

                final var auth = attrs.getRequest().getHeader(HttpHeaders.AUTHORIZATION);

                if (auth != null)
                    request.getHeaders().set(HttpHeaders.AUTHORIZATION, auth);

            }

            return execution.execute(request, body);

        };

    }

}