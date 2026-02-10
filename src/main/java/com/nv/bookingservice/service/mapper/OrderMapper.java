package com.nv.bookingservice.service.mapper;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import org.mapstruct.*;


@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface OrderMapper {

    @Mapping(target = "tickets", ignore = true)
    @Mapping(target = "thumbnail", source = "thumbnail", qualifiedByName = "removeHttps")
    void updateOrder(CreateBookingForm.Order source,
                     @MappingTarget CreateBookingForm.Order target);

    @Named("removeHttps")
    default String removeHttps(String url) {
        if (url == null) return null;
        return url.replaceFirst("^https://", "");
    }
}
