package org.kgromov.client;

import com.netflix.discovery.EurekaClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.netflix.eureka.EurekaInstanceConfigBean;
import org.springframework.cloud.netflix.eureka.serviceregistry.EurekaRegistration;
import org.springframework.cloud.netflix.eureka.serviceregistry.EurekaServiceRegistry;
import org.springframework.context.annotation.Bean;

@Slf4j
@SpringBootApplication
public class EurekaClientApplication {

    static void main(String[] args) {
        SpringApplication.run(EurekaClientApplication.class, args);
    }

    @Bean
    ApplicationRunner applicationRunner(
            @Value("${spring.application.name}") String clientServiceName,
            EurekaClient eurekaClient,
            DiscoveryClient discoveryClient,
            EurekaServiceRegistry serviceRegistry
    ) {
        return _ -> {
            eurekaClient.getApplications().getRegisteredApplications().forEach(app -> log.info(app.toString()));

            discoveryClient.getInstances(clientServiceName)
                    .stream()
                    .map(serviceInstance ->  (EurekaRegistration) serviceInstance)
                    .forEach(registration ->  {
                        Object status = serviceRegistry.getStatus(registration);
                        log.info("{} registration status = {}", clientServiceName, status);
                        serviceRegistry.deregister(registration);
                    });
        };
    }
}
