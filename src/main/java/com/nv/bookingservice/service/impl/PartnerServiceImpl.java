package com.nv.bookingservice.service.impl;

import com.nv.bookingservice.api.view.PartnerView;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.model.Partner;
import com.nv.bookingservice.repositories.PartnerRepository;
import com.nv.bookingservice.service.PartnerService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Tieppv
 * @date 8/8/2025 - 10:48 AM
 * Description:
 */
@Service
@AllArgsConstructor
public class PartnerServiceImpl implements PartnerService {
    private final PartnerRepository partnerRepository;
    private final ModelMapper modelMapper;
    private final ApplicationConfig applicationConfig;

    @Override
    public List<PartnerView> getListPartnerActive(String type) {
        List<Partner> list = partnerRepository.findByTypeAndStatus(type, 1);
        List<PartnerView> partnerViewList = new ArrayList<>();
        for (Partner p : list) {
            PartnerView partnerView = modelMapper.map(p, PartnerView.class);
            partnerView.setLogoUrl(p.getLogoUrl() != null ? applicationConfig.getCdnUrl() + p.getLogoUrl() : null);

            if(p.getRedirectUrl() != null && p.getRedirectUrl().startsWith("/api")) {
                partnerView.setRedirectUrl(applicationConfig.getBusinessUrl() + p.getRedirectUrl());
            } else {
                partnerView.setRedirectUrl(p.getRedirectUrl() != null ? p.getRedirectUrl() : null);
            }

            partnerViewList.add(partnerView);
        }
        return partnerViewList;
    }
}
