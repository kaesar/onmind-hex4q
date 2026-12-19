package co.onmind.hex.infrastructure.controllers;

import co.onmind.hex.application.dto.ErrorResponse;
import co.onmind.hex.application.dto.in.SendEmailRequestDto;
import co.onmind.hex.application.ports.in.SendEmailTrait;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.Map;

@Path("/api/v1/notifications")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EmailController {

    private static final Logger logger = Logger.getLogger(EmailController.class);

    private final SendEmailTrait sendEmailTrait;

    @ConfigProperty(name = "app.notification.email.endpoint-enabled", defaultValue = "false")
    boolean enabled;

    public EmailController(SendEmailTrait sendEmailTrait) {
        this.sendEmailTrait = sendEmailTrait;
    }

    @POST
    @Path("/email")
    public Response sendEmail(@Valid SendEmailRequestDto request) {
        if (!enabled) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ErrorResponse.of("NOT_FOUND", "Email endpoint is disabled", "/api/v1/notifications/email"))
                    .build();
        }
        logger.infof("Sending email to: %s", request.to());
        sendEmailTrait.sendEmail(request);
        return Response.ok(Map.of("message", "Email sent successfully")).build();
    }
}
