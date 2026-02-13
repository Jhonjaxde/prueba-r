package uce.edu.config;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class ConsulConfig {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsulConfig.class);
    
    void onStart(@Observes StartupEvent ev) {
        LOGGER.info("=== Consul Configuration Initialized ===");
        LOGGER.info("Service: clientes-service");
        LOGGER.info("Consul Host: 127.0.0.1:8500");
        LOGGER.info("Service Discovery: Enabled via Smallrye Stork");
        LOGGER.info("Health Check: Enabled at /q/health");
        LOGGER.info("========================================");
    }
}
