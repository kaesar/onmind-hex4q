package co.onmind.hex.application.mappers;

import co.onmind.hex.application.dto.in.CreateRoleRequestDto;
import co.onmind.hex.application.dto.out.RoleResponseDto;
import co.onmind.hex.domain.models.Role;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class RoleMapper {

    public RoleResponseDto toResponseDto(Role role) {
        if (role == null) return null;
        return new RoleResponseDto(role.getId(), role.getName(), role.getCreatedAt());
    }

    public List<RoleResponseDto> toResponseDtoList(List<Role> roles) {
        if (roles == null) return List.of();
        return roles.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    public Role toDomain(CreateRoleRequestDto dto) {
        if (dto == null) return null;
        return new Role(dto.name());
    }
}
