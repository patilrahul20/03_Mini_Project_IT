package com.example.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class SwaggerConfig {

	@Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
        		.group("public-api")
                .packagesToScan("com.example.controller") // scan only this package
                .pathsToMatch("/**")  // all paths in that package
                .build();
    }
}
