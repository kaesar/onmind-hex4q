package co.onmind.hex.application.mappers;

import co.onmind.hex.application.dto.out.StoreItemResponseDto;
import co.onmind.hex.domain.models.StoreItem;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class StoreMapper {

    public StoreItemResponseDto toResponseDto(StoreItem item) {
        if (item == null) return null;
        return new StoreItemResponseDto(item.key(), item.size(), item.lastModified(), item.eTag());
    }

    public List<StoreItemResponseDto> toResponseDtoList(List<StoreItem> items) {
        if (items == null) return List.of();
        return items.stream().map(this::toResponseDto).collect(Collectors.toList());
    }
}
