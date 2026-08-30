package com.aquatrack.plant.repository;

import com.aquatrack.plant.dto.response.AdminPlantSummary;
import com.aquatrack.plant.dto.response.CatalogPlantSummary;
import com.aquatrack.plant.dto.response.MyPlantSummary;
import com.aquatrack.plant.dto.response.PlantIdentity;
import com.aquatrack.plant.entity.Plant;
import com.aquatrack.common.enums.PlantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlantRepository extends JpaRepository<Plant, Long> {

    Optional<Plant> findByPlantOwnerIdAndId(Long plantOwnerId, Long id);

    @Query("""
        SELECT new com.aquatrack.plant.dto.response.AdminPlantSummary
        (p.id, p.plantName, p.imageUrl, p.plantOwner.id, p.plantOwner.username, p.plantStatus,
        p.pricePerCane, COUNT(aa.id), p.createdAt)
        FROM Plant p LEFT JOIN p.availabilityAreas aa
        WHERE (:plantStatus IS NULL OR LOWER(:plantStatus) = LOWER(p.plantStatus))
        GROUP BY p.id, p.plantName, p.plantOwner.id, p.plantOwner.username, p.plantStatus,
        p.pricePerCane, p.createdAt
    """)
    Page<AdminPlantSummary> adminPlantSummary(@Param("plantStatus") PlantStatus plantStatus,
                                              Pageable pageable);

    @Query("""
    SELECT DISTINCT p FROM Plant p JOIN FETCH p.plantOwner o 
    LEFT JOIN FETCH p.availabilityAreas aa
    LEFT JOIN FETCH aa.area a
    WHERE p.id = :id
    """)
    Optional<Plant> getPlantByIdWithOwnerAndAreas(@Param("id") Long id);

    @Query("""
    SELECT new com.aquatrack.plant.dto.response.MyPlantSummary
    (p.id, p.plantName, p.imageUrl, p.plantStatus, p.pricePerCane, COUNT(aa.id),
    p.createdAt)
    FROM Plant p JOIN p.availabilityAreas aa
    WHERE p.plantOwner.id = :ownerId
    GROUP BY p.id, p.plantName, p.plantStatus, p.pricePerCane, p.createdAt
    """)
    Page<MyPlantSummary> myPlantSummary(@Param("ownerId")  Long ownerId,
                                        Pageable pageable);

    @Query("""
    SELECT p FROM Plant p JOIN FETCH p.availabilityAreas aa
    JOIN FETCH aa.area a 
    WHERE p.id = :id AND p.plantOwner.id = :ownerId
    """)
    Optional<Plant> getPlantByIdWithAreas(@Param("id") Long id,
                                          @Param("ownerId") Long ownerId);

    @Query("""
    SELECT DISTINCT new com.aquatrack.plant.dto.response.CatalogPlantSummary
    (p.id, p.plantName, p.imageUrl, p.pricePerCane)
    FROM Plant p JOIN p.availabilityAreas aa JOIN aa.area a
    WHERE (:plantName IS NULL OR LOWER(p.plantName) LIKE LOWER(CONCAT("%", :plantName, "%")))
    AND (:areaName IS NULL OR LOWER(a.areaName) LIKE LOWER(CONCAT("%", :areaName, "%")))
    AND (:city IS NULL OR LOWER(a.city) = LOWER(:city))
    AND p.plantStatus = 'ACTIVE' AND p.plantOwner.accountStatus = 'ACTIVE'
    """)
    Page<CatalogPlantSummary> catalogPlantSummary(
            @Param("plantName") String plantName,
            @Param("areaName") String areaName,
            @Param("city")  String city,
            Pageable pageable);


    @Query("""
    SELECT DISTINCT p FROM Plant p JOIN FETCH p.plantOwner o 
    JOIN FETCH p.availabilityAreas aa
    JOIN FETCH aa.area a
    WHERE p.id = :id AND p.plantStatus = 'ACTIVE' 
    AND p.plantOwner.accountStatus = 'ACTIVE'
    """)
    Optional<Plant> getCatalogPlantByIdWIthArea(@Param("id") Long id);

    long countByPlantStatus(PlantStatus status);

    @Query("SELECT new com.aquatrack.plant.dto.response.PlantIdentity(p.id, p.plantName, p.plantStatus) " +
            "FROM Plant p WHERE p.plantOwner.id = :ownerId")
    List<PlantIdentity> findPlantIdentitiesByOwnerId(@Param("ownerId") Long ownerId);
}
