package at.htl.api;

import at.htl.model.booking.CreateBookingRequest;
import at.htl.workloads.booking.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/bookings")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookingResource {

    private final BookingService bookingService;

    public BookingResource(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @POST
    public Response book(@NotNull @Valid CreateBookingRequest request) {
        return Response.status(Response.Status.CREATED).entity(bookingService.book(request)).build();
    }

    // Composite Key -> beide Teile in den Pfad
    @PUT
    @Path("/{memberId}/{sessionId}/cancel")
    public Response cancel(@PathParam("memberId") Long memberId, @PathParam("sessionId") Long sessionId) {
        return Response.ok(bookingService.cancel(memberId, sessionId)).build();
    }

    @PUT
    @Path("/{memberId}/{sessionId}/attended")
    public Response attended(@PathParam("memberId") Long memberId, @PathParam("sessionId") Long sessionId) {
        return Response.ok(bookingService.markAttended(memberId, sessionId)).build();
    }
}
