package com.nv.bookingservice.service;


import com.nv.bookingservice.api.view.PartnerView;

import java.util.List;

/**
 * @author Tieppv
 * @date 8/8/2025 - 10:38 AM
 * Description:
 */
public interface PartnerService {
    List<PartnerView> getListPartnerActive(String type);
}
