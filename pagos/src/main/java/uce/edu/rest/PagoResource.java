package uce.edu.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import uce.edu.db.Pago;
import uce.edu.dto.PagoDTO;
import uce.edu.servicios.PagoService;

import java.util.List;

@Path("/pagos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PagoResource {
    
    @Inject
    PagoService service;
    
    @GET
    public Response listar() {
        List<Pago> pagos = service.listar();
        return Response.ok(pagos).build();
    }
    
    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") Long id) {
        Pago pago = service.obtenerPorId(id);
        if (pago == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(pago).build();
    }
    
    @GET
    @Path("/prestamo/{prestamoId}")
    public Response obtenerPorPrestamo(@PathParam("prestamoId") Integer prestamoId) {
        List<Pago> pagos = service.obtenerPorPrestamoId(prestamoId);
        return Response.ok(pagos).build();
    }
    
    @POST
    public Response crear(PagoDTO dto) {
        try {
            Pago pago = service.crear(dto);
            return Response.status(Response.Status.CREATED).entity(pago).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
    
    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, PagoDTO dto) {
        Pago pago = service.actualizar(id, dto);
        if (pago == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(pago).build();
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
