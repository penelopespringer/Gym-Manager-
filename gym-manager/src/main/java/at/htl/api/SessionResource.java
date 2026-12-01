package at.htl.api;

import at.htl.workloads.booking.BookingService;
import at.htl.workloads.course.CourseService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/sessions")
@Produces(MediaType.APPLICATION_JSON)
public class SessionResource {

    private final CourseService courseService;
    private final BookingService bookingService;

    public SessionResource(CourseService courseService, BookingService bookingService) {
        this.courseService = courseService;
        this.bookingService = bookingService;
    }

    // kommende Sessions mit freien Plaetzen
    @GET
    @Path("/spots")
    public Response spots(@QueryParam("courseId") Long courseId) {
        return Response.ok(courseService.getSpots(courseId)).build();
    }

    @PUT
    @Path("/{id}/cancel")
    public Response cancel(@PathParam("id") Long id) {
        return Response.ok(courseService.cancelSession(id)).build();
    }

    @GET
    @Path("/{id}/bookings")
    public Response bookings(@PathParam("id") Long id) {
        return Response.ok(bookingService.getForSession(id)).build();
    }
}
