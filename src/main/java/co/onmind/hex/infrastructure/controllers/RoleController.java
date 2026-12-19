package co.onmind.hex.infrastructure.controllers;

import co.onmind.hex.application.dto.in.CreateRoleRequestDto;
import co.onmind.hex.application.dto.in.UpdateRoleRequestDto;
import co.onmind.hex.application.dto.out.RoleResponseDto;
import co.onmind.hex.application.ports.in.CreateRoleTrait;
import co.onmind.hex.application.ports.in.GetRoleTrait;
import co.onmind.hex.application.usecases.RoleUseCase;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.Map;

@Path("/api/v1/roles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoleController {

    private static final Logger logger = Logger.getLogger(RoleController.class);

    private final CreateRoleTrait createRoleTrait;
    private final GetRoleTrait getRoleTrait;
    private final RoleUseCase roleUseCase;

    public RoleController(CreateRoleTrait createRoleTrait, GetRoleTrait getRoleTrait, RoleUseCase roleUseCase) {
        this.createRoleTrait = createRoleTrait;
        this.getRoleTrait = getRoleTrait;
        this.roleUseCase = roleUseCase;
    }

    @POST
    public Response createRole(@Valid CreateRoleRequestDto request) {
        logger.infof("Creating new role with name: %s", request.name());
        RoleResponseDto response = createRoleTrait.createRole(request);
        logger.infof("Successfully created role with ID: %d", response.id());
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateRole(@PathParam("id") Long id, @Valid UpdateRoleRequestDto request) {
        logger.infof("Updating role with ID: %d and new name: %s", id, request.name());
        RoleResponseDto response = roleUseCase.updateRole(id, request.name());
        logger.infof("Successfully updated role with ID: %d", response.id());
        return Response.ok(response).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteRole(@PathParam("id") Long id) {
        logger.infof("Deleting role with ID: %d", id);
        roleUseCase.deleteRole(id);
        logger.infof("Successfully deleted role with ID: %d", id);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}")
    public Response getRoleById(@PathParam("id") Long id) {
        logger.infof("Retrieving role with ID: %d", id);
        RoleResponseDto response = getRoleTrait.getRoleById(id);
        logger.infof("Successfully retrieved role: %s", response.name());
        return Response.ok(response).build();
    }

    @GET
    public Response getAllRoles() {
        logger.info("Retrieving all roles");
        List<RoleResponseDto> response = getRoleTrait.getAllRoles();
        logger.infof("Successfully retrieved %d roles", response.size());
        return Response.ok(response).build();
    }

    @GET
    @Path("/search")
    public Response searchRoles(@QueryParam("name") String name) {
        logger.infof("Searching roles with pattern: %s", name);
        List<RoleResponseDto> response = getRoleTrait.getRolesByNamePattern(name);
        logger.infof("Found %d roles matching pattern: %s", response.size(), name);
        return Response.ok(response).build();
    }

    @GET
    @Path("/count")
    public Response getRoleCount() {
        logger.info("Getting role count");
        long count = roleUseCase.countRoles();
        logger.infof("Total roles count: %d", count);
        return Response.ok(Map.of("count", count)).build();
    }
}
