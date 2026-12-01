package at.htl.api;

import at.htl.model.equipment.CreateDefectRequest;
import at.htl.model.equipment.CreateEquipmentRequest;
import at.htl.workloads.equipment.EquipmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/equipment")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EquipmentResource {

    private final EquipmentService equipmentService;

    public EquipmentResource(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GET
    public Response getAll() {
        return Response.ok(equipmentService.getAll()).build();
    }

    @POST
    public Response create(@NotNull @Valid CreateEquipmentRequest request) {
        return Response.status(Response.Status.CREATED).entity(equipmentService.create(request)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        equipmentService.delete(id);
        return Response.noContent().build();
    }

    @POST
    @Path("/{id}/defects")
    public Response reportDefect(@PathParam("id") Long id, @NotNull @Valid CreateDefectRequest request) {
        return Response.status(Response.Status.CREATED).entity(equipmentService.reportDefect(id, request)).build();
    }

    @GET
    @Path("/defects")
    public Response openDefects() {
        return Response.ok(equipmentService.getOpenDefects()).build();
    }

    @PUT
    @Path("/defects/{defectId}/resolve")
    public Response resolve(@PathParam("defectId") Long defectId) {
        return Response.ok(equipmentService.resolveDefect(defectId)).build();
    }
}
