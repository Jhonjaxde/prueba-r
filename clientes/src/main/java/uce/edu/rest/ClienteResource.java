package uce.edu.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import uce.edu.db.Cliente;
import uce.edu.dto.ClienteDTO;
import uce.edu.servicios.ClienteService;

import java.util.List;

@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {
    
    @Inject
    ClienteService service;
    
    @GET
    public Response listar() {
        List<Cliente> clientes = service.listar();
        return Response.ok(clientes).build();
    }
    
    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") Long id) {
        Cliente cliente = service.obtenerPorId(id);
        if (cliente == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(cliente).build();
    }
    
    @POST
    public Response crear(ClienteDTO dto) {
        Cliente cliente = service.crear(dto);
        return Response.status(Response.Status.CREATED).entity(cliente).build();
    }
    
    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, ClienteDTO dto) {
        Cliente cliente = service.actualizar(id, dto);
        if (cliente == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(cliente).build();
    }
    
    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {
        boolean eliminado = service.eliminar(id);
        if (!eliminado) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }
}
