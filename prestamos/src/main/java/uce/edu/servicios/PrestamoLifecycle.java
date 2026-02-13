package uce.edu.servicios;

import io.quarkus.runtime.StartupEvent;
import io.quarkus.runtime.ShutdownEvent;
import io.vertx.mutiny.core.Vertx;
import io.vertx.mutiny.ext.consul.ConsulClient;
import io.vertx.ext.consul.CheckOptions;
import io.vertx.ext.consul.ConsulClientOptions;
import io.vertx.ext.consul.ServiceOptions;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class PrestamoLifecycle {

    @Inject
    Vertx vertx;

    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8020")
    Integer appPort;

    @ConfigProperty(name = "consul.service.address", defaultValue = "localhost")
    String serviceAddress;

    @ConfigProperty(name = "quarkus.consul.host", defaultValue = "127.0.0.1")
    String consulHost;

    @ConfigProperty(name = "quarkus.consul.port", defaultValue = "8500")
    Integer consulPort;

    String serviceId;
    ConsulClient consulClient;

    public void init(@Observes StartupEvent event) {
        System.out.println("*****PrestamoLifecycle.init() - Intentando registrar servicio en Consul");
        try {
            ConsulClientOptions options = new ConsulClientOptions()
                    .setHost(consulHost)
                    .setPort(consulPort)
                    .setConnectTimeout(2000);

            this.consulClient = ConsulClient.create(vertx, options);

            serviceId = UUID.randomUUID().toString();
            var urlcheck = String.format("http://%s:%d/q/health/live", serviceAddress, appPort);
            var checkOptions = new CheckOptions()
                    .setHttp(urlcheck)
                    .setInterval("10s")
                    .setDeregisterAfter("10s");

            var tags = List.of(
                    "serviceTipo=rest",
                    "modulo=prestamos"
            );

            ServiceOptions serviceOptions = new ServiceOptions()
                    .setName("prestamos-service")
                    .setId(serviceId)
                    .setAddress(serviceAddress)
                    .setPort(appPort)
                    .setCheckOptions(checkOptions)
                    .setTags(tags);

            consulClient.registerService(serviceOptions)
                    .subscribe().with(
                            ok -> System.out.println("✓ Servicio prestamos-service registrado en Consul"),
                            err -> System.out.println("⚠ WARN: No se pudo registrar en Consul (¿está corriendo?): " + err.getMessage())
                    );

        } catch (Exception e) {
            System.out.println("⚠ WARN: Consul-Bootstrap error (es seguro ignorar en desarrollo): " + e.getMessage());
            System.out.println("  Para usar Consul: docker run -d -p 8500:8500 --name consul consul:latest");
        }
    }

    public void stop(@Observes ShutdownEvent ev) {
        System.out.println("*****PrestamoLifecycle.stop() - Desregistrando servicio de Consul");
        try {
            ConsulClientOptions options = new ConsulClientOptions()
                    .setHost(consulHost)
                    .setPort(consulPort);

            ConsulClient client = ConsulClient.create(vertx, options);

            client.deregisterService(serviceId)
                    .subscribe().with(
                            unused -> System.out.println("✓ Servicio desregistrado: " + serviceId),
                            err -> System.out.println("⚠ Error desregistrando servicio: " + err.getMessage())
                    );
        } catch (Exception e) {
            System.out.println("⚠ Error en PrestamoLifecycle.stop(): " + e.getMessage());
        }
    }
}
