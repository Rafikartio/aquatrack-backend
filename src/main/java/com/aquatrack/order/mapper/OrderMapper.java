package com.aquatrack.order.mapper;

import com.aquatrack.order.dto.response.AdminOrderDetails;
import com.aquatrack.order.dto.response.CustomerOrderDetails;
import com.aquatrack.order.dto.response.OwnerOrderDetails;
import com.aquatrack.order.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "plant.plantName", target = "plantName")
    @Mapping(source = "plant.imageUrl", target = "plantImageUrl")
    @Mapping(source = "area.areaName", target = "areaName")
    CustomerOrderDetails toCustomerDetails(Order order);

    @Mapping(source = "customer.username", target = "customerName")
    @Mapping(source = "customer.phone", target = "customerPhone")
    @Mapping(source = "area.areaName", target = "areaName")
    OwnerOrderDetails toOwnerDetails(Order order);

    @Mapping(source = "plant.plantName", target = "plantName")
    @Mapping(source = "customer.username", target = "customerName")
    @Mapping(source = "customer.phone", target = "customerPhone")
    @Mapping(source = "area.areaName", target = "areaName")
    AdminOrderDetails toAdminDetails(Order order);
}