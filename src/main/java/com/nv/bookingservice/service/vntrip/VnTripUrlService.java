package com.nv.bookingservice.service.vntrip;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nv.bookingservice.api.forms.VnTripPostbackForm;
import com.nv.bookingservice.api.view.ResponseObject;
import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.exception.BusinessException;
import com.nv.bookingservice.infrastructure.vntrip.constants.ConstUrl;
import com.nv.bookingservice.infrastructure.vntrip.constants.VnTripResponseCode;
import com.nv.bookingservice.infrastructure.vntrip.payload.request.RedirectURLRequest;
import com.nv.bookingservice.model.document.BookingOrder;
import com.nv.bookingservice.repositories.nosql.BookingOrderRepository;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.*;

import static com.nv.bookingservice.utils.SecurityUtils.calculateHmac;

/**
 * @author Tieppv
 * @date 4/23/2025 - 2:53 PM
 * Description:
 */
@Service
@AllArgsConstructor
public class VnTripUrlService {
    private static final Logger log = LoggerFactory.getLogger(VnTripUrlService.class);
    private final VnTripAuthenticationService vnTripAuthenticationService;
    private final ExecuteRequestService executeRequestService;
    private final Environment env;
    private final ModelMapper modelMapper;
    private final BookingOrderRepository bookingOrderRepository;
    private final ApplicationConfig applicationConfig;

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
        body.put("headers", buildHeaderQuery());

        ResponseEntity<ResponseObject> response = executeRequestService
                .executePostRequest(applicationConfig.getExternalApiUrl() + ConstUrl.GET_URL_WEB_VIEW, body, null,
                        ResponseObject.class);

        assert response.getBody() != null;
        result.put("url", response.getBody().getData());

        return result;
    }

    private Map<String, String> buildHeaderQuery() {
        String token = vnTripAuthenticationService.getAccessToken(env.getProperty("vntrip.partner.id"));
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    public void handleVnTripPostback(VnTripPostbackForm request) {
        Gson gson = new Gson();
        String jsonData = gson.toJson(request);
        String verifyToken = createToken(jsonData, env.getProperty("postback.vntrip.secret-key"));
        if (!verifyToken.equals(request.getToken())) {
            throw new BusinessException(VnTripResponseCode.TOKEN_INVALID);
        }

        BookingOrder bookingOrder = bookingOrderRepository.findByOrderCode(request.getOrderCode());
        if (bookingOrder == null) {
            bookingOrder = modelMapper.map(request, BookingOrder.class);
            bookingOrder.setPartnerCode("VNTRIP");
            bookingOrder.setOrderStatus(request.getOrderStatus().toUpperCase());
            bookingOrder.setTotalPrice(request.getTotalPrice().doubleValue());

            Map<String, Object> moreInfo = new HashMap<>();
            moreInfo.put("email", request.getEmail());
            moreInfo.put("phone", request.getPhone());
            moreInfo.put("first_name", request.getFirstName());
            moreInfo.put("last_name", request.getLastName());

            bookingOrder.setMoreInfo(moreInfo);
        } else {
            bookingOrder.setOrderStatus(request.getOrderStatus().toUpperCase());
        }
        bookingOrderRepository.save(bookingOrder);
    }

    private String createToken(String jsonData, String secretKey) {
        JsonObject rootJson = JsonParser.parseString(jsonData).getAsJsonObject();

        List<String> keys = new ArrayList<>();

        for (String key : rootJson.keySet()) {
            if (key.equals("token")) {
                continue;
            }

            JsonElement element = rootJson.get(key);
            if (element.isJsonPrimitive()) {
                keys.add(key);
            }
        }

        // 2. Sắp xếp TÊN KHÓA theo thứ tự tăng dần (A-Z)
        Collections.sort(keys);
        StringBuilder baseString = new StringBuilder();

        // 3. Nối GIÁ TRỊ theo thứ tự các khóa đã sắp xếp
        for (String key : keys) {
            String value;

            if (key.equals("totalPrice")) {
                value = normalizeFloat(rootJson.get(key).getAsFloat());
            } else {
                value = rootJson.get(key).getAsString();
            }

            baseString.append(value);
        }
        String token = "";
        try {
            token = calculateHmac(baseString.toString(), secretKey);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return token;
    }

    private String normalizeFloat(float value) {
        return new DecimalFormat("0.00").format(value);
    }
}
