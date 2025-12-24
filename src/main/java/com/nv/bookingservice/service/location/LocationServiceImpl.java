package com.nv.bookingservice.service.location;

import com.nv.bookingservice.api.view.location.LocationListView;
import com.nv.bookingservice.model.Province;
import com.nv.bookingservice.model.Ward;
import com.nv.bookingservice.repositories.ProvinceRepository;
import com.nv.bookingservice.repositories.WardRepository;
import com.nv.bookingservice.service.LocationService;
import jakarta.annotation.Resource;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LocationServiceImpl implements LocationService {

    @Resource
    private ProvinceRepository provinceRepository;

    @Resource
    private WardRepository wardRepository;

    @Resource
    private ModelMapper modelMapper;

    @Override
    public List<LocationListView> getProvinceList(String name, Pageable pageable) {
        List<Province> provinceList = provinceRepository.getListProvinces(name, pageable);
        if (provinceList != null) {
            return provinceList.stream().map(p -> modelMapper.map(p, LocationListView.class)).toList();
        }
        return new ArrayList<>();
    }

    @Override
    public List<LocationListView> getWardList(String name, Integer provinceId, Pageable pageable) {
        List<Ward> wardList = wardRepository.getListWards(name, provinceId, pageable);
        if (wardList != null) {
            return wardList.stream().map(w -> modelMapper.map(w, LocationListView.class)).toList();
        }
        return new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> getInpirationLocation(){
        return List.of(
                Map.of("id", "5555bee2c4a1608e6e9a1610",        "name", "Hà Nội",        "isSmall", false, "background",""),
                Map.of("id", "5555bf02c4a1608e6e9a1672",   "name", "Hồ Chí Minh",   "isSmall", false),
                Map.of("id", "5555bef7c4a1608e6e9a164e",       "name", "Đà Nẵng",       "isSmall", false),
                Map.of("id", "",      "name", "Phú Quốc",      "isSmall", true),
                Map.of("id", "",     "name", "Nha Trang",     "isSmall", true),

                Map.of("id", "",       "name", "Hạ Long",       "isSmall", true),
                Map.of("id", "5555bf08c4a1608e6e9a1684",           "name", "Huế",           "isSmall", false),
                Map.of("id", "",        "name", "Đà Lạt",        "isSmall", true),
                Map.of("id", "5555bef2c4a1608e6e9a1640",     "name", "Ninh Bình",     "isSmall", false),
                Map.of("id", "",          "name", "Sapa",          "isSmall", true),
                Map.of("id", "5555bef4c4a1608e6e9a1648",    "name", "Quảng Bình",    "isSmall", false),

                Map.of("id", "",      "name", "Quy Nhơn",      "isSmall", true),
                Map.of("id", "",    "name", "Phan Thiết",    "isSmall", true),
                Map.of("id", "5555bee3c4a1608e6e9a1612",      "name", "Hà Giang",      "isSmall", false)
        );
    }
}
