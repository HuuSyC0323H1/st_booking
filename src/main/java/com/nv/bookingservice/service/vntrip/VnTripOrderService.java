package com.nv.bookingservice.service.vntrip;

import lombok.AllArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

/**
 * @author Tieppv
 * @date 4/25/2025 - 4:11 PM
 * Description:
 */
@AllArgsConstructor
@Service
public class VnTripOrderService {
    private final VnTripAuthenticationService vnTripAuthenticationService;
    private final ExecuteRequestService executeRequestService;
    private final Environment env;
}
