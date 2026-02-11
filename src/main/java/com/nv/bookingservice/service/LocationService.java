package com.nv.bookingservice.service;

import com.nv.bookingservice.api.view.location.CountryListView;
import com.nv.bookingservice.api.view.location.LocationListView;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public interface LocationService {
    List<LocationListView> getProvinceList(String name, Pageable pageable);

    List<LocationListView> getWardList(String name, Integer provinceId, Pageable pageable);

    List<Map<String, Object>> getInpirationLocation(String keyword);

    List<Map<String, Object>> getAllRegion(String langCode);

    Boolean syncLocationSql();

    List<CountryListView> getCountry(String name, String langCode, Pageable pageable);

}
