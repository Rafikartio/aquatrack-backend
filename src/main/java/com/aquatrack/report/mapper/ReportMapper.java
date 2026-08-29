package com.aquatrack.report.mapper;

import com.aquatrack.report.dto.response.ReportDetails;
import com.aquatrack.report.entity.Report;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReportMapper {

    @Mapping(target = "plantName", expression = "java(report.getPlant() != null ? report.getPlant().getPlantName() : null)")
    @Mapping(target = "reporterName", expression = "java(report.getReporter() != null ? report.getReporter().getUsername() : report.getReporterName())")
    @Mapping(target = "reporterContact", expression = "java(report.getReporter() != null ? report.getReporter().getPhone() : report.getReporterContact())")
    ReportDetails toDetails(Report report);
}