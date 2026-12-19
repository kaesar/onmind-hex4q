package co.onmind.hex.infrastructure.configuration;

import co.onmind.hex.domain.services.RoleService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

@ApplicationScoped
public class ApplicationConfiguration {

    @Produces
    @ApplicationScoped
    public RoleService roleService() {
        return new RoleService();
    }
}
