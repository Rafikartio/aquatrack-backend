package com.aquatrack.area.service;

import com.aquatrack.area.dto.AreaResponse;
import com.aquatrack.area.dto.CreateAreaRequest;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.area.entity.Area;
import com.aquatrack.area.mapper.AreaMapper;
import com.aquatrack.area.repository.AreaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AreaService {

    private final AreaRepository areaRepository;
    private final AreaMapper areaMapper;

    @Transactional
    public AreaResponse createArea(CreateAreaRequest request) {
        Area area = areaMapper.toEntity(request);
        areaRepository.save(area);
        log.info("Area created with id {}", area.getId());
        return areaMapper.toResponse(area);
    }

    @Transactional(readOnly = true)
    public PageResponse<AreaResponse> getAllAreas(Pageable pageable) {
        Page<Area> areas = areaRepository.findAll(pageable);
        return new PageResponse<>(areas.map(areaMapper::toResponse));
    }


}
