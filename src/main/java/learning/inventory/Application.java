package learning.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point. Spring scans this package and its children for beans,
 * configures the web server and wires collaborators declared in constructors.
 */
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        // Start the Spring context and embedded HTTP server.
        SpringApplication.run(Application.class, args);
    }
}
