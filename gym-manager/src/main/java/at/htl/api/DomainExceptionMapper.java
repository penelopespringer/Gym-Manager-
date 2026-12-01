package at.htl.api;

import at.htl.error.DomainException;
import at.htl.error.DuplicateException;
import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

@Provider
public class DomainExceptionMapper implements ExceptionMapper<DomainException> {

    @Override
    public Response toResponse(DomainException exception) {
        var status = switch (exception) {
            case NotFoundException e -> Response.Status.NOT_FOUND;
            case DuplicateException e -> Response.Status.BAD_REQUEST;
            case InvalidRequestException e -> Response.Status.BAD_REQUEST;
        };
        // message mitschicken damit der client was anzeigen kann
        return Response.status(status)
                .entity(Map.of("message", exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
