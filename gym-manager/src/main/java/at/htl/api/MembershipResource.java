package at.htl.api;

import at.htl.model.membership.CreateMembershipRequest;
import at.htl.model.membership.RenewRequest;
import at.htl.workloads.membership.MembershipService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/memberships")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MembershipResource {

    private final MembershipService membershipService;

    public MembershipResource(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @POST
    public Response create(@NotNull @Valid CreateMembershipRequest request) {
        return Response.status(Response.Status.CREATED).entity(membershipService.create(request)).build();
    }

    @PUT
    @Path("/{id}/renew")
    public Response renew(@PathParam("id") Long id, @NotNull @Valid RenewRequest request) {
        return Response.ok(membershipService.renew(id, request.months())).build();
    }

    @GET
    @Path("/expiring")
    public Response expiring(@QueryParam("days") @DefaultValue("30") int days, @QueryParam("type") String type) {
        return Response.ok(membershipService.getExpiring(days, type)).build();
    }

    @GET
    @Path("/{id}/payments")
    public Response payments(@PathParam("id") Long id) {
        return Response.ok(membershipService.getPayments(id)).build();
    }
}
