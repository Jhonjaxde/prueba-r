package uce.edu.servicios;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Alternativa 1: Con URL hardcodeada (actual)
 * @RegisterRestClient(baseUri = "http://localhost:8010")
 * 
 * Alternativa 2: Con Smallrye Stork (Service Discovery)
 * @RegisterRestClient(baseUri = "stork://clientes-service")
 * 
 * Para usar Stork, descomenta la línea anterior y asegúrate de que
 * application.properties tiene la configuración de Stork para clientes
 */

@RegisterRestClient(baseUri = "http://localhost:8010")
@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
public interface ClienteClient {
    
    @GET
    @Path("/{id}")
    Object obtenerCliente(@PathParam("id") Integer id);
}
