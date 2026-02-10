package com.nv.bookingservice.service.mapper;

import com.nv.bookingservice.api.forms.NotificationForm;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.Map;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface NotifyMapper {

    @Mapping(target = "info", ignore = true)
    Map<String, Object> mapDataNotification(NotificationForm notificationForm);
}
