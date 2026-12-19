package co.onmind.hex.infrastructure.webclients.client;

import co.onmind.hex.application.dto.AbcRequest;
import co.onmind.hex.application.dto.AbcResponse;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/abc")
@RegisterRestClient(configKey = "abc-api")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AbcClient {

    @POST
    AbcResponse post(AbcRequest request);
}
