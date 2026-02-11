package com.nv.bookingservice.service.location;

import com.nv.bookingservice.api.view.location.CountryListView;
import com.nv.bookingservice.api.view.location.LocationListView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.model.Province;
import com.nv.bookingservice.model.Ward;
import com.nv.bookingservice.model.document.Country;
import com.nv.bookingservice.model.document.Region;
import com.nv.bookingservice.model.elk.ProvinceElk;
import com.nv.bookingservice.model.elk.WardElk;
import com.nv.bookingservice.repositories.ProvinceRepository;
import com.nv.bookingservice.repositories.WardRepository;
import com.nv.bookingservice.repositories.elk.ProvinceElkRepository;
import com.nv.bookingservice.repositories.elk.WardElkRepository;
import com.nv.bookingservice.repositories.nosql.RegionCustomRepository;
import com.nv.bookingservice.service.LocationService;
import com.nv.bookingservice.utils.StringUtilCustom;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
public class LocationServiceImpl implements LocationService {

    @Resource
    private ProvinceRepository provinceRepository;
    @Resource
    private WardRepository wardRepository;
    @Resource
    private RegionCustomRepository regionCustomRepository;
    @Resource
    private ApplicationConfig applicationConfig;
    @Resource
    private ModelMapper modelMapper;
    @Resource
    private ProvinceElkRepository provinceElkRepository;
    @Resource
    private WardElkRepository wardElkRepository;
    @Resource
    private MongoTemplate mongoTemplate;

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

    private String removeAccent(String s) {
        if (s == null) return "";
        String temp = Normalizer.normalize(s, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        return pattern.matcher(temp).replaceAll("").replace('đ','d').replace('Đ','D');
    }

    @Override
    public List<Map<String, Object>> getInpirationLocation(String keyword) {
        List<Map<String, Object>> allLocations = List.of(
                Map.of("id", "5555bee2c4a1608e6e9a1610", "address", "Hà Nội", "isSmall", false, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlHn()),
                Map.of("id", "5555bf02c4a1608e6e9a1672", "address", "Hồ Chí Minh", "isSmall", false, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlHcm()),
                Map.of("id", "5555bef7c4a1608e6e9a164e", "address", "Đà Nẵng", "isSmall", false, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlDn()),
                Map.of("id", "", "address", "Phú Quốc", "isSmall", true, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlPq()),
                Map.of("id", "", "address", "Nha Trang", "isSmall", true, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlNt()),
                Map.of("id", "", "address", "Hạ Long", "isSmall", true, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlHl()),
                Map.of("id", "5555bf08c4a1608e6e9a1684", "address", "Huế", "isSmall", false, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlHue()),
                Map.of("id", "", "address", "Đà Lạt", "isSmall", true, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlDl()),
                Map.of("id", "5555bef2c4a1608e6e9a1640", "address", "Ninh Bình", "isSmall", false, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlNb()),
                Map.of("id", "", "address", "Sapa", "isSmall", true, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlHn()),
                Map.of("id", "5555bef4c4a1608e6e9a1648", "address", "Quảng Bình", "isSmall", false, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlQb()),
                Map.of("id", "", "address", "Quy Nhơn", "isSmall", true, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlQn()),
                Map.of("id", "", "address", "Phan Thiết", "isSmall", true, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlPt()),
                Map.of("id", "5555bee3c4a1608e6e9a1612", "address", "Hà Giang", "isSmall", false, "background", applicationConfig.getCdnUrl() + applicationConfig.getUrlHg())
        );

        if (keyword == null || keyword.trim().isEmpty()) {
            return allLocations;
        }
        String searchKey = removeAccent(keyword.trim().toLowerCase());

        return allLocations.stream()
                .filter(location -> {
                    String address = (String) location.get("address");
                    String normalizedAddress = removeAccent(address.toLowerCase());
                    return normalizedAddress.contains(searchKey);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getAllRegion(String langCode) {
        List<Region> regionList = regionCustomRepository.getAllRegionCustom(langCode);
        return regionList.stream().map(
                region -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", region.getId());
                    map.put("address", region.getName());
                    map.put("isSmall", true);
                    map.put("background", applicationConfig.getCdnUrl() + "/" + applicationConfig.getBucketCms() + "/" + region.getLogo());
                    return map;
                }
        ).toList();
    }

    public Boolean syncLocationSql() {
        try {
            log.info("starting scan");
            List<Province> provinceList = provinceRepository.findAll();
            List<Ward> wardList = wardRepository.findAll();

            List<ProvinceElk> provinceElks = provinceList.stream()
                    .map(p -> modelMapper.map(p, ProvinceElk.class))
                    .toList();
            provinceElkRepository.saveAll(provinceElks);
            log.info("done scan provinceElks");
            List<WardElk> batch = new ArrayList<>(100);

            int count = 0;
            for (Ward w : wardList) {
                batch.add(modelMapper.map(w, WardElk.class));

                if (batch.size() == 100) {
                    wardElkRepository.saveAll(batch);
                    batch.clear();
                    count += count;
                    log.info("done scan 100 ward lần {}", count);
                }
            }
            log.info("done");
            return true;
        } catch (Exception e) {
            log.error(e.getMessage());
            return false;
        }
    }
    @Override
    public List<CountryListView> getCountry(String name, String langCode, Pageable pageable) {
        Query query = new Query();
        if (!StringUtilCustom.isEmpty(langCode)) {
            query.addCriteria(
                    Criteria.where("langCode").is(langCode)
            );
        }
        if (StringUtils.isNotBlank(name)) {
            String keyword = name.trim();
            if (StringUtilCustom.isChinese(keyword)) {
                query.addCriteria(Criteria.where("name").regex(Pattern.quote(keyword)));
            } else if (StringUtilCustom.hasVietnameseAccent(keyword)) {
                String noAccent = StringUtilCustom.removeAccent(keyword);
                query.addCriteria(Criteria.where("nameNoAccent").regex(Pattern.quote(noAccent), "i"));

            } else {
                String noAccent = StringUtilCustom.removeAccent(keyword);
                query.addCriteria(
                        new Criteria().orOperator(
                                Criteria.where("name").regex(Pattern.quote(keyword), "i"),
                                Criteria.where("nameNoAccent")
                                        .regex(Pattern.quote(noAccent), "i"))
                );
            }
    }
        query.with(pageable);
        List<Country> countryList = mongoTemplate.find(query, Country.class);
        return countryList.stream()
                .map(c -> modelMapper.map(c, CountryListView.class))
                .toList();
    }
}
