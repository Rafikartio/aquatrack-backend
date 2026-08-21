package com.aquatrack.plant.service;

import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.area.entity.Area;
import com.aquatrack.common.exception.StorageException;
import com.aquatrack.common.storage.CloudinaryService;
import com.aquatrack.common.storage.StoredFile;
import com.aquatrack.plant.dto.request.CreatePlantRequest;
import com.aquatrack.plant.dto.request.UpdatePlantStatusRequest;
import com.aquatrack.plant.dto.response.*;
import com.aquatrack.plant.entity.AvailabilityArea;
import com.aquatrack.plant.entity.Plant;
import com.aquatrack.user.entity.User;
import com.aquatrack.common.enums.PlantStatus;
import com.aquatrack.common.exception.ResourceNotFoundException;
import com.aquatrack.common.exception.ValidationException;
import com.aquatrack.auth.security.jwt.CurrentUserProvider;
import com.aquatrack.plant.mapper.PlantMapper;
import com.aquatrack.area.repository.AreaRepository;
import com.aquatrack.plant.repository.PlantRepository;
import com.aquatrack.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlantService {

    private final PlantRepository plantRepository;
    private final UserRepository userRepository;
    private final AreaRepository areaRepository;
    private final CurrentUserProvider currentUserProvider;
    private final PlantMapper plantMapper;
    private final CloudinaryService cloudinaryService;

    @Transactional
    public PlantResponse createPlant(CreatePlantRequest request){
        User plantOwner = userRepository
                .getReferenceById(currentUserProvider.getCurrentUser().getId());

        List<Area> areas = areaRepository.findAllById(request.areaIdz());
        if(areas.size() != request.areaIdz().size()) {
            throw new ResourceNotFoundException("Areas not found");
        }

        Plant plant = plantMapper.toEntity(request);
        plant.setPlantOwner(plantOwner);

        List<AvailabilityArea> availabilityAreas = new ArrayList<>();

        for(Area area : areas) {
            AvailabilityArea availabilityArea = AvailabilityArea.builder()
                    .plant(plant)
                    .area(area)
                    .build();

            availabilityAreas.add(availabilityArea);
        }
        plant.setAvailabilityAreas(availabilityAreas);
        plantRepository.save(plant);
        log.info("Plant Created successfully with name {}", plant.getPlantName());

        return  plantMapper.toResponse(plant);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminPlantSummary> getAdminPlantSummary(PlantStatus plantStatus,
                                                                Pageable pageable) {
        return new PageResponse<>
                (plantRepository.adminPlantSummary(plantStatus, pageable));
    }

    @Transactional(readOnly = true)
    public AdminPlantDetails getAdminPlantDetails(Long id) {
        Plant plant = plantRepository.getPlantByIdWithOwnerAndAreas(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plant Not Found"));
        return plantMapper.toAdminPlantDetails(plant);
    }

    @Transactional(readOnly = true)
    public PageResponse<MyPlantSummary> getMyPlantSummary(Pageable pageable) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        return new PageResponse<>(plantRepository.myPlantSummary(ownerId, pageable));
    }

    @Transactional(readOnly = true)
    public MyPlantDetails getMyPlantDetails(Long id) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Plant plant = plantRepository.getPlantByIdWithAreas(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Plant Not Found"));
        return plantMapper.toMyPlantDetails(plant);
    }

    @Transactional
    public PlantResponse uploadPlantImage(Long id, MultipartFile file) {
        StoredFile storedFile = null;
        try {
            Plant plant = plantRepository
                    .findByPlantOwnerIdAndId(currentUserProvider.getCurrentUserId(), id)
                    .orElseThrow(() -> new ResourceNotFoundException("Plant Not Found"));

            String oldImage = plant.getImagePublicId();

            storedFile = cloudinaryService.storedFile(file);
            plant.setImagePublicId(storedFile.publicId());
            plant.setImageUrl(storedFile.secureUrl());
            plantRepository.save(plant);

            if(oldImage != null) {
                cloudinaryService.deleteFile(oldImage);
            }
            log.info("Plant Image Uploaded successfully with name {}", plant.getPlantName());

            return plantMapper.toResponse(plant);
        }catch (Exception e) {
            log.error(e.getMessage());
            if(storedFile != null) {
                try {
                    cloudinaryService.deleteFile(storedFile.publicId());
                }catch(StorageException se) {
                    log.error(se.getMessage());
                }
            }
            throw e;
        }
    }

    @Transactional
    public void deletePlantImage(Long id) {
        Plant plant = plantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plant Not Found"));

        if(plant.getImagePublicId() == null){
            return;
        }
        cloudinaryService.deleteFile(plant.getImagePublicId());
        plant.setImagePublicId(null);
        plant.setImageUrl(null);
        plantRepository.save(plant);

        log.info("Plant Image Deleted successfully with name {}", plant.getPlantName());
    }

    @Transactional
    public void updatePlantStatus(Long id, UpdatePlantStatusRequest request) {
        Plant plant = plantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plant Not Found"));

        validateStatusTransition(plant.getPlantStatus(), request.plantStatus());

        plant.setPlantStatus(request.plantStatus());
        plantRepository.save(plant);

        log.info("plant status changed from {} to {}",
                plant.getPlantStatus(), request.plantStatus());
    }

    private void validateStatusTransition(
            PlantStatus current,
            PlantStatus next) {

        boolean valid = switch (current) {
            case PENDING -> next == PlantStatus.ACTIVE || next == PlantStatus.REJECTED;
            case ACTIVE -> next == PlantStatus.INACTIVE;
            case INACTIVE -> next == PlantStatus.ACTIVE;
            case REJECTED -> false;
        };

        if (!valid) {
            throw new ValidationException("Cannot change this plant status");
        }
    }


}
