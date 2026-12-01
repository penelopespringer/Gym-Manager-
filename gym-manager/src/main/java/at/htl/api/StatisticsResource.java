package at.htl.api;

import at.htl.workloads.checkin.CheckInService;
import at.htl.workloads.course.CourseService;
import at.htl.workloads.membership.MembershipService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/statistics")
@Produces(MediaType.APPLICATION_JSON)
public class StatisticsResource {

    private final CheckInService checkInService;
    private final CourseService courseService;
    private final MembershipService membershipService;

    public StatisticsResource(CheckInService checkInService, CourseService courseService, MembershipService membershipService) {
        this.checkInService = checkInService;
        this.courseService = courseService;
        this.membershipService = membershipService;
    }

    @GET
    @Path("/active-members")
    public Response activeMembers(@QueryParam("min") @DefaultValue("3") long min) {
        return Response.ok(checkInService.getMostActive(min)).build();
    }

    @GET
    @Path("/trainer-utilization")
    public Response trainerUtilization() {
        return Response.ok(courseService.getTrainerUtilization()).build();
    }

    @GET
    @Path("/revenue")
    public Response revenue() {
        return Response.ok(membershipService.getRevenuePerMonth()).build();
    }
}
