package com.expensetracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig
{
    @Bean
    public OpenAPI expenseTrackerOpenAPI()
    {
        return new OpenAPI()
                .info(new Info()
                        .title("Expense Tracker API")
                        .description("REST API for managing expenses, filtering transactions and generating spending summaries.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Expense Tracker API")));
    }
}