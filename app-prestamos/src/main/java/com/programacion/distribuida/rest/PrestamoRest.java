package com.programacion.distribuida.rest;

import com.programacion.distribuida.db.Prestamo;
import com.programacion.distribuida.repo.PrestamoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/prestamos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class PrestamoRest {

    @Inject
    PrestamoRepository prestamoRepository;

    @GET
    public List<Prestamo> findAll() {
        return prestamoRepository.listAll();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Integer id) {
        return prestamoRepository.findByIdOptional(id)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @POST
    @Transactional
    public Response create(Prestamo prestamo) {
        prestamoRepository.persist(prestamo);
        return Response.status(Response.Status.CREATED).entity(prestamo).build();
    }
}
