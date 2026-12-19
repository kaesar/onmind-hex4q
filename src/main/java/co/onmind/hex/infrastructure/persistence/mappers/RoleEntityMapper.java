package co.onmind.hex.infrastructure.persistence.mappers;

import co.onmind.hex.domain.models.Role;
import co.onmind.hex.infrastructure.persistence.entities.RoleEntity;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class RoleEntityMapper {
    
    public Role toDomain(RoleEntity entity) {
        if (entity == null) return null;
        return new Role(entity.id, entity.name, entity.createdAt);
    }
    
    public RoleEntity toEntity(Role role) {
        if (role == null) return null;
        RoleEntity entity = new RoleEntity();
        entity.id = role.getId();
        entity.name = role.getName();
        entity.createdAt = role.getCreatedAt();
        return entity;
    }
    
    public List<Role> toDomainList(List<RoleEntity> entities) {
        if (entities == null) return List.of();
        return entities.stream().map(this::toDomain).collect(Collectors.toList());
    }
}
