package at.htl.api;

import at.htl.model.checkin.CheckInRequest;
import at.htl.workloads.checkin.CheckInService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/checkins")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CheckInResource {

    private final CheckInService checkInService;

    public CheckInResource(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @POST
    public Response checkIn(@NotNull @Valid CheckInRequest request) {
        return Response.status(Response.Status.CREATED).entity(checkInService.checkIn(request.memberId())).build();
    }

    @PUT
    @Path("/{id}/checkout")
    public Response checkOut(@PathParam("id") Long id) {
        return Response.ok(checkInService.checkOut(id)).build();
    }

    @GET
    @Path("/open")
    public Response open() {
        return Response.ok(checkInService.getOpen()).build();
    }
}
