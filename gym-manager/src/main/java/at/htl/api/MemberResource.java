package at.htl.api;

import at.htl.model.member.CreateMemberRequest;
import at.htl.model.member.UpdateMemberRequest;
import at.htl.workloads.booking.BookingService;
import at.htl.workloads.member.MemberService;
import at.htl.workloads.membership.MembershipService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/members")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MemberResource {

    private final MemberService memberService;
    private final MembershipService membershipService;
    private final BookingService bookingService;

    public MemberResource(MemberService memberService, MembershipService membershipService, BookingService bookingService) {
        this.memberService = memberService;
        this.membershipService = membershipService;
        this.bookingService = bookingService;
    }

    @GET
    public Response getAll() {
        return Response.ok(memberService.getAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return Response.ok(memberService.getById(id)).build();
    }

    @POST
    public Response create(@NotNull @Valid CreateMemberRequest request) {
        return Response.status(Response.Status.CREATED).entity(memberService.create(request)).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, @NotNull UpdateMemberRequest request) {
        return Response.ok(memberService.update(id, request)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        memberService.delete(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/memberships")
    public Response getMemberships(@PathParam("id") Long id) {
        return Response.ok(membershipService.getForMember(id)).build();
    }

    @GET
    @Path("/{id}/bookings")
    public Response getBookings(@PathParam("id") Long id) {
        return Response.ok(bookingService.getForMember(id)).build();
    }
}
