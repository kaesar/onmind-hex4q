package co.onmind.hex.infrastructure.controllers;

import co.onmind.hex.application.dto.out.StoreItemResponseDto;
import co.onmind.hex.application.ports.in.ListStoreTrait;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.List;

@Path("/api/v1/store")
@Produces(MediaType.APPLICATION_JSON)
public class StoreController {

    private static final Logger logger = Logger.getLogger(StoreController.class);

    private final ListStoreTrait listStoreTrait;

    public StoreController(ListStoreTrait listStoreTrait) {
        this.listStoreTrait = listStoreTrait;
    }

    @GET
    @Path("/items")
    public Response listItems(@QueryParam("bucket") String bucket) {
        logger.infof("Listing store items for bucket: %s", bucket);
        List<StoreItemResponseDto> response = listStoreTrait.listItems(bucket);
        logger.infof("Found %d items in bucket: %s", response.size(), bucket);
        return Response.ok(response).build();
    }
}
