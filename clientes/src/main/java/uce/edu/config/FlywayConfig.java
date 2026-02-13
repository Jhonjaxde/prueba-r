package uce.edu.config;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.flywaydb.core.Flyway;

@ApplicationScoped
public class FlywayConfig {
    
    void onStart(@Observes StartupEvent ev) {
        // Flyway se ejecuta automáticamente en Quarkus mediante la configuración
        // en application.properties (quarkus.flyway.migrate-at-start=true)
        // Esta clase puede usarse para lógica adicional de inicialización si es necesario
    }
}
