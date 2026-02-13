package uce.edu.servicios;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Alternativa 1: Con URL hardcodeada (actual)
 * @RegisterRestClient(baseUri = "http://localhost:8020")
 * 
 * Alternativa 2: Con Smallrye Stork (Service Discovery)
 * @RegisterRestClient(baseUri = "stork://prestamos-service")
 * 
 * Para usar Stork, descomenta la línea anterior y asegúrate de que
 * application.properties tiene la configuración de Stork para prestamos
 */

@RegisterRestClient(baseUri = "http://localhost:8020")
@Path("/prestamos")
@Produces(MediaType.APPLICATION_JSON)
public interface PrestamoClient {
    
    @GET
    @Path("/{id}")
    Object obtenerPrestamo(@PathParam("id") Integer id);
}
