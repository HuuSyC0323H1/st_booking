package com.nv.bookingservice.service.vntrip;

import com.nv.bookingservice.infrastructure.vntrip.constants.ConstUrl;
import com.nv.bookingservice.infrastructure.vntrip.payload.request.RedirectURLRequest;
import com.nv.bookingservice.infrastructure.vntrip.payload.response.RedirectURLResponse;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Tieppv
 * @date 4/23/2025 - 2:53 PM
 * Description:
 */
@Service
@AllArgsConstructor
public class VnTripUrlService {
    private final VnTripAuthenticationService vnTripAuthenticationService;
    private final ExecuteRequestService executeRequestService;
    private final Environment env;

    public Map<String, Object> getRedirectURL(RedirectURLRequest request) {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> result = new HashMap<>();
        if (StringUtils.isNotBlank(request.getPartnerId())) {
            body.put("partner_id", request.getPartnerId());
        }

        if (StringUtils.isNotBlank(request.getEmail())) {
            body.put("email", request.getEmail());
        }

        if (StringUtils.isNotBlank(request.getPhoneNumber())) {
            body.put("phone_number", request.getPhoneNumber());
        }
        body.put("type", request.getType());

        ResponseEntity<RedirectURLResponse> response = executeRequestService
                .executePostRequest(env.getProperty("vntrip.server.url") + ConstUrl.GET_URL_WEB_VIEW, body, buildHeaderQuery(),
                        RedirectURLResponse.class);

        if (response != null) {
            result.put("url", response.getBody().getData());
        }

        return result;
    }

    private Map<String, String> buildHeaderQuery() {
        String token = vnTripAuthenticationService.getAccessToken(env.getProperty("vntrip.partner.id"));
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }
}
