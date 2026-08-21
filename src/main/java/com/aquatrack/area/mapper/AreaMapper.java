package com.aquatrack.area.mapper;

import com.aquatrack.area.dto.AreaResponse;
import com.aquatrack.area.dto.CreateAreaRequest;
import com.aquatrack.area.entity.Area;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AreaMapper {

    Area toEntity(CreateAreaRequest request);
    AreaResponse toResponse(Area area);
}
