package com.fitnesss.activityservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = "com.fitnesss.activityservice.repository")
//@EnableMongoAuditing
public class MongoConfig {
    // MongoDB configuration class for explicit repository scanning
}

