package com.library;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

/**
 * Main entry point for the Library Management System application.
 * 
 * This Spring Boot application provides a comprehensive solution for managing
 * library resources including books, authors, categories, and publishers.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@SpringBootApplication
public class LibraryApplication {

    private static final Logger logger = LoggerFactory.getLogger(LibraryApplication.class);
    
    private final Environment environment;
    
    public LibraryApplication(Environment environment) {
        this.environment = environment;
    }

    /**
     * Main method to start the Spring Boot application.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(LibraryApplication.class);
        Environment env = app.run(args).getEnvironment();
        logApplicationStartup(env);
    }
    
    /**
     * Event listener that executes when the application is fully started and ready.
     * Logs additional information about the running application.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("========================================");
        logger.info("Library Management System is now ready!");
        logger.info("Active profiles: {}", Arrays.toString(environment.getActiveProfiles()));
        logger.info("========================================");
    }
    
    /**
     * Logs detailed information about the application startup including
     * access URLs and active profiles.
     * 
     * @param env the Spring Environment containing configuration properties
     */
    private static void logApplicationStartup(Environment env) {
        String protocol = "http";
        String serverPort = env.getProperty("server.port", "8080");
        String contextPath = env.getProperty("server.servlet.context-path", "/");
        String hostAddress = "localhost";
        
        try {
            hostAddress = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            logger.warn("Could not determine host address, using localhost");
        }
        
        String[] activeProfiles = env.getActiveProfiles();
        String profiles = activeProfiles.length == 0 ? "default" : String.join(", ", activeProfiles);
        
        logger.info("\n----------------------------------------------------------\n" +
                    "\t'{}' is running!\n" +
                    "\tLocal:      \t{}://localhost:{}{}\n" +
                    "\tExternal:   \t{}://{}:{}{}\n" +
                    "\tSwagger UI: \t{}://localhost:{}{}/swagger-ui/\n" +
                    "\tH2 Console: \t{}://localhost:{}{}/h2-console\n" +
                    "\tProfile(s): \t{}\n" +
                    "----------------------------------------------------------",
                env.getProperty("spring.application.name", "Library Management System"),
                protocol, serverPort, contextPath,
                protocol, hostAddress, serverPort, contextPath,
                protocol, serverPort, contextPath,
                protocol, serverPort, contextPath,
                profiles
        );
    }
}
// Documentation update
// Final: Version 1.0 ready
// Release: v1.0.0
// Release: v1.0.0
