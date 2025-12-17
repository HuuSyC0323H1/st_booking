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
}
