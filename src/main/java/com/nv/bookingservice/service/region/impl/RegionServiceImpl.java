package com.nv.bookingservice.service.region.impl;

import com.nv.bookingservice.api.view.region.RegionView;
import com.nv.bookingservice.repositories.nosql.RegionCustomRepository;
import com.nv.bookingservice.service.region.RegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegionServiceImpl implements RegionService {

    private final RegionCustomRepository regionCustomRepository;

    @Override
    public Page<RegionView> getPageRegion(String name, Pageable pageable) {
        return regionCustomRepository.getPageRegion("vi", name, pageable);
    }
}
