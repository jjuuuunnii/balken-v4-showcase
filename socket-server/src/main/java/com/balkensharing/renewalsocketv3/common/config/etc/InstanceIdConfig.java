package com.balkensharing.renewalsocketv3.common.config.etc;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class InstanceIdConfig {

    @Bean
    public String applicationInstanceId() {
        return UUID.randomUUID().toString();
    }
}
