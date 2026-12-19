package co.onmind.hex.transverse.exceptions;

import co.onmind.hex.application.dto.ErrorResponse;
import co.onmind.hex.domain.exceptions.DuplicateRoleException;
import co.onmind.hex.domain.exceptions.RoleNotFoundException;
import io.smallrye.faulttolerance.api.RateLimitException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.eclipse.microprofile.faulttolerance.exceptions.BulkheadException;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.jboss.logging.Logger;

@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Throwable> {

    private static final Logger logger = Logger.getLogger(GlobalExceptionHandler.class);

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof RoleNotFoundException) {
            return map(Response.Status.NOT_FOUND, "NOT_FOUND", exception.getMessage());
        }
        if (exception instanceof DuplicateRoleException) {
            return map(Response.Status.CONFLICT, "CONFLICT", exception.getMessage());
        }
        if (exception instanceof IllegalArgumentException) {
            return map(Response.Status.BAD_REQUEST, "VALIDATION_ERROR", exception.getMessage());
        }
        if (exception instanceof CircuitBreakerOpenException || 
            exception instanceof BulkheadException || 
            exception instanceof RateLimitException) {
            return map(Response.Status.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", 
                "The downstream service is temporarily unavailable, please retry later.");
        }

        if (exception instanceof jakarta.ws.rs.WebApplicationException wae) {
            return wae.getResponse();
        }
        
        logger.error("Unexpected error occurred", exception);
        return map(Response.Status.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", 
            "An unexpected error occurred. Please try again later.");
    }

    private Response map(Response.Status status, String code, String message) {
        ErrorResponse errorResponse = ErrorResponse.of(code, message, uriInfo.getPath());
        return Response.status(status).entity(errorResponse).build();
    }
}
