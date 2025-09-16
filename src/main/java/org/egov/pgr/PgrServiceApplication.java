package org.egov.pgr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the PGR (Public Grievance Redressal) service.
 * 
 * This class bootstraps the Spring Boot application, enabling auto-configuration
 * and component scanning for all sub-packages under org.egov.pgr.
 */
@SpringBootApplication
public class PgrServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PgrServiceApplication.class, args);
    }
}
