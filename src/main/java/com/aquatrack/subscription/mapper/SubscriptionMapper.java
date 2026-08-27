package com.aquatrack.subscription.mapper;

import com.aquatrack.subscription.dto.response.AdminSubscriptionDetails;
import com.aquatrack.subscription.dto.response.CustomerSubscriptionDetails;
import com.aquatrack.subscription.dto.response.OwnerSubscriptionDetails;
import com.aquatrack.subscription.entity.Subscription;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {


    @Mapping(source = "plant.id", target = "plantId")
    @Mapping(source = "plant.plantName", target = "plantName")
    @Mapping(source = "plant.imageUrl", target = "plantImageUrl")
    @Mapping(source = "plant.pricePerCane", target = "pricePerCane")
    @Mapping(source = "area.areaName", target = "areaName")
    CustomerSubscriptionDetails toCustomerDetails(Subscription subscription);

    @Mapping(source = "customer.username", target = "customerName")
    @Mapping(source = "customer.phone", target = "customerPhone")
    @Mapping(source = "customer.email", target = "customerEmail")
    @Mapping(source = "plant.plantName", target = "plantName")
    @Mapping(source = "plant.pricePerCane", target = "pricePerCane")
    @Mapping(source = "area.areaName", target = "areaName")
    OwnerSubscriptionDetails toOwnerDetails(Subscription subscription);


    @Mapping(source = "customer.id", target = "customerId")
    @Mapping(source = "customer.username", target = "customerName")
    @Mapping(source = "customer.phone", target = "customerPhone")
    @Mapping(source = "plant.id", target = "plantId")
    @Mapping(source = "plant.plantName", target = "plantName")
    @Mapping(source = "plant.pricePerCane", target = "pricePerCane")
    @Mapping(source = "area.areaName", target = "areaName")
    AdminSubscriptionDetails toAdminDetails(Subscription subscription);
}
