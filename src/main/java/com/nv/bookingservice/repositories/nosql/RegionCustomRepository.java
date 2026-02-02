package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.api.view.region.RegionView;
import com.nv.bookingservice.model.document.Region;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RegionCustomRepository {
    List<Region> getRegionCustom(String text, String langCode);

    List<Region> getAllRegionCustom(String langCode);

    Region getRegionSingle(String id, String langCode);

    List<Region> getRegionList(List<String> id, String langCode);

    Page<RegionView> getPageRegion(String langCode, String keyword, Pageable pageable);
}
