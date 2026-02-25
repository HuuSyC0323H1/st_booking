package com.nv.bookingservice.service.mapper;

import com.nv.bookingservice.api.forms.NotificationForm;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.HashMap;
import java.util.Map;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface NotifyMapper {

    default Map<String, Object> mapDataNotification(NotificationForm form) {
        Map<String, Object> map = new HashMap<>();

        putIfNotNull(map, "type", form.getType());
        putIfNotNull(map, "userId", form.getUserId());
        putIfNotNull(map, "accounts", form.getAccounts());
        putIfNotNull(map, "code", form.getCode());
        putIfNotNull(map, "orderCode", form.getOrderCode());
        putIfNotNull(map, "langCode", form.getLangCode());
        putIfNotNull(map, "reason", form.getReason());

        return map;
    }

    private static void putIfNotNull(Map<String, Object> map, String key, Object value) {
        if (value != null) {
            map.put(key, value);
        }
    }
}
