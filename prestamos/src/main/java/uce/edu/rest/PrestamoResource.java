package uce.edu.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import uce.edu.db.Prestamo;
import uce.edu.dto.PrestamoDTO;
import uce.edu.servicios.PrestamoService;

import java.util.List;

@Path("/prestamos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PrestamoResource {
    
    @Inject
    PrestamoService service;
    
    @GET
    public Response listar() {
        List<Prestamo> prestamos = service.listar();
        return Response.ok(prestamos).build();
    }
    
    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") Long id) {
        Prestamo prestamo = service.obtenerPorId(id);
        if (prestamo == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(prestamo).build();
    }
    
    @GET
    @Path("/cliente/{clienteId}")
    public Response obtenerPorCliente(@PathParam("clienteId") Integer clienteId) {
        List<Prestamo> prestamos = service.obtenerPorClienteId(clienteId);
        return Response.ok(prestamos).build();
    }
    
    @POST
    public Response crear(PrestamoDTO dto) {
        try {
            Prestamo prestamo = service.crear(dto);
            return Response.status(Response.Status.CREATED).entity(prestamo).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
    
    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, PrestamoDTO dto) {
        Prestamo prestamo = service.actualizar(id, dto);
        if (prestamo == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(prestamo).build();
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
