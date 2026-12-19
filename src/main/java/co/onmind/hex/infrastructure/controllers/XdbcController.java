package co.onmind.hex.infrastructure.controllers;

import co.onmind.hex.application.dto.out.SheetResponseDto;
import co.onmind.hex.application.ports.in.XdbcSheetTrait;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

@Path("/api/v1/xdb")
@Produces(MediaType.APPLICATION_JSON)
public class XdbcController {

    private static final Logger logger = Logger.getLogger(XdbcController.class);

    private final XdbcSheetTrait xdbcSheetTrait;

    public XdbcController(XdbcSheetTrait xdbcSheetTrait) {
        this.xdbcSheetTrait = xdbcSheetTrait;
    }

    @GET
    @Path("/sheet")
    public Response getSheet() {
        logger.info("Retrieving XDB sheet");
        SheetResponseDto response = xdbcSheetTrait.getSheet();
        return Response.ok(response).build();
    }
}
