package com.aquatrack.billing.mapper;

import com.aquatrack.billing.dto.response.InvoiceDetails;
import com.aquatrack.billing.entity.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InvoiceMapper {

    @Mapping(target = "invoiceNumber", expression = "java(\"INV-\" + invoice.getId())")
    @Mapping(source = "subscription.id", target = "subscriptionId")
    @Mapping(source = "subscription.plant.plantName", target = "plantName")
    @Mapping(source = "subscription.plant.plantOwner.username", target = "plantOwnerName")
    @Mapping(source = "subscription.plant.plantOwner.phone", target = "plantOwnerPhone")
    @Mapping(source = "subscription.customer.username", target = "customerName")
    @Mapping(source = "subscription.area.areaName", target = "areaName")
    @Mapping(source = "subscription.deliveryAddress", target = "deliveryAddress")
    InvoiceDetails toDetails(Invoice invoice);
}