package com.nv.bookingservice.service.region;

import com.nv.bookingservice.api.view.region.RegionView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RegionService {

    Page<RegionView> getPageRegion(String name, Pageable pageable);
}
