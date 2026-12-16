package se.yrgo.orderservice.client;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** Creates the {@link RestClient} used to call productservice. */
@Configuration
@EnableConfigurationProperties(ProductServiceProperties.class)
public class RestClientConfig {
    /**
     * Creates a client that adds a service token to every request.
     *
     * @param properties    holds the productservice URL
     * @param tokenProvider creates the service token
     * @return a client for productservice
     */
    @Bean
    RestClient productRestClient(ProductServiceProperties properties, ServiceTokenProvider tokenProvider) {
        return RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .requestInterceptor((request, body, execution) -> {
                    request.getHeaders().setBearerAuth(tokenProvider.getToken());
                    return execution.execute(request, body);
                })
                .build();
    }
}
