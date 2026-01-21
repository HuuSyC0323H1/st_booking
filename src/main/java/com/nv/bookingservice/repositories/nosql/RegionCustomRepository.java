package com.nv.bookingservice.repositories.nosql;

import com.nv.bookingservice.model.document.Region;

import java.util.List;

public interface RegionCustomRepository {
    List<Region> getRegionCustom(String text, String langCode);

    List<Region> getAllRegionCustom(String langCode);

    Region getRegionSingle(String id, String langCode);

    List<Region> getRegionList(List<String> id, String langCode);
}
