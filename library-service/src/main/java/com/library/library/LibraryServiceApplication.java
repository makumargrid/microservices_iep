package com.library.library;

import com.library.library.config.LibraryProperties;
import com.library.library.config.LoadBalancerStrategyConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;

@SpringBootApplication
@EnableConfigurationProperties(LibraryProperties.class)
@LoadBalancerClients({
        @LoadBalancerClient(name = "users-service", configuration = LoadBalancerStrategyConfiguration.class),
        @LoadBalancerClient(name = "books-service", configuration = LoadBalancerStrategyConfiguration.class)
})
public class LibraryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryServiceApplication.class, args);
    }
}
