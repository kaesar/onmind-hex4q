package co.onmind.hex.infrastructure.persistence.adapters;

import co.onmind.hex.application.ports.out.RoleRepositoryPort;
import co.onmind.hex.domain.models.Role;
import co.onmind.hex.infrastructure.persistence.entities.RoleEntity;
import co.onmind.hex.infrastructure.persistence.mappers.RoleEntityMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class RoleRepositoryAdapter implements RoleRepositoryPort {

    private final RoleEntityMapper entityMapper;

    public RoleRepositoryAdapter(RoleEntityMapper entityMapper) {
        this.entityMapper = entityMapper;
    }

    @Override
    public Role save(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        RoleEntity entity = entityMapper.toEntity(role);
        if (entity.id == null) {
            entity.persistAndFlush();
        } else {
            // Panache Active Record works with attached entities. 
            // In a real app we might need to merge if detached.
            RoleEntity existing = RoleEntity.findById(entity.id);
            if (existing != null) {
                existing.name = entity.name;
                entity = existing;
            } else {
                entity.persistAndFlush();
            }
        }

        return entityMapper.toDomain(entity);
    }

    @Override
    public Optional<Role> findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        return RoleEntity.<RoleEntity>findByIdOptional(id)
                .map(entityMapper::toDomain);
    }

    @Override
    public List<Role> findAll() {
        List<RoleEntity> entities = RoleEntity.listAll();
        return entityMapper.toDomainList(entities);
    }

    @Override
    public boolean existsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        return RoleEntity.existsByName(name.trim());
    }

    @Override
    public Optional<Role> findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        return RoleEntity.findByName(name.trim())
                .map(entityMapper::toDomain);
    }

    @Override
    public List<Role> findByNameContainingIgnoreCase(String pattern) {
        if (pattern == null || pattern.trim().isEmpty()) {
            throw new IllegalArgumentException("Pattern cannot be null or blank");
        }
        List<RoleEntity> entities = RoleEntity.findByNameContainingIgnoreCase(pattern.trim());
        return entityMapper.toDomainList(entities);
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        RoleEntity.deleteById(id);
    }

    @Override
    public long count() {
        return RoleEntity.count();
    }
}
