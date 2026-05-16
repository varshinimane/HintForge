package com.hintforge.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * AppConfig - Application-wide Spring configuration.
 *
 * @Configuration tells Spring this class defines beans.
 * Beans are managed objects that Spring creates and injects where needed.
 */
@Configuration
public class AppConfig {

    // Read connect timeout from application.properties
    @Value("${http.client.connect-timeout:5000}")
    private int connectTimeout;

    // Read read timeout from application.properties
    @Value("${http.client.read-timeout:30000}")
    private int readTimeout;

    /**
     * RestTemplate Bean
     *
     * RestTemplate is Spring's HTTP client for making REST API calls.
     * We configure timeouts to avoid hanging requests.
     *
     * @Bean tells Spring to manage this object in its container.
     * Other classes can then @Autowired it or inject it via constructor.
     */
    @Bean
    public RestTemplate restTemplate() {
        // Configure HTTP timeouts
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);   // How long to wait for connection
        factory.setReadTimeout(readTimeout);          // How long to wait for response

        return new RestTemplate(factory);
    }
}
