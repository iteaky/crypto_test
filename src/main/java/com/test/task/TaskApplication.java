package com.test.task;

import com.test.task.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Spring Boot application entry point.
 */
@SpringBootApplication
@EnableCaching
@EnableConfigurationProperties(AppProperties.class)
public class TaskApplication {

	/**
	 * Starts the Spring Boot application.
	 *
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(TaskApplication.class, args);
	}

}
