package com.nv.bookingservice.service.mapper;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;


@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface OrderMapper {

    @Mapping(target = "tickets", ignore = true)
    void updateOrder(CreateBookingForm.Order source,
                     @MappingTarget CreateBookingForm.Order target);
}
