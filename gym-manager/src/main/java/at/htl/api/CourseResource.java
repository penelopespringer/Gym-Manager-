package at.htl.api;

import at.htl.model.course.CourseLevel;
import at.htl.model.course.CreateCourseRequest;
import at.htl.model.course.CreateSessionRequest;
import at.htl.workloads.course.CourseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/courses")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CourseResource {

    private final CourseService courseService;

    public CourseResource(CourseService courseService) {
        this.courseService = courseService;
    }

    // alle Filter optional, z.B. /api/courses?title=yoga&level=BEGINNER
    @GET
    public Response search(@QueryParam("title") String title,
                           @QueryParam("level") CourseLevel level,
                           @QueryParam("categoryId") Long categoryId,
                           @QueryParam("trainerId") Long trainerId) {
        return Response.ok(courseService.search(title, level, categoryId, trainerId)).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return Response.ok(courseService.getById(id)).build();
    }

    @POST
    public Response create(@NotNull @Valid CreateCourseRequest request) {
        return Response.status(Response.Status.CREATED).entity(courseService.create(request)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        courseService.delete(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/sessions")
    public Response getSessions(@PathParam("id") Long id) {
        return Response.ok(courseService.getSessions(id)).build();
    }

    @POST
    @Path("/{id}/sessions")
    public Response addSession(@PathParam("id") Long id, @NotNull @Valid CreateSessionRequest request) {
        return Response.status(Response.Status.CREATED).entity(courseService.addSession(id, request)).build();
    }

    @GET
    @Path("/trainers")
    public Response trainers() {
        return Response.ok(courseService.getTrainers()).build();
    }

    @GET
    @Path("/rooms")
    public Response rooms() {
        return Response.ok(courseService.getRooms()).build();
    }

    @GET
    @Path("/categories")
    public Response categories() {
        return Response.ok(courseService.getCategories()).build();
    }
}
