package com.nv.bookingservice.infrastructure.vntrip.constants;

/**
 * @author Tieppv
 * @date 4/24/2025 - 1:16 PM
 * Description:
 */
public class ConstUrl {
    public static final String BASE_URL = "/external-api/vntrip";
    public static final String AUTHENTICATION = BASE_URL + "/get-token";
    public static final String AUTHENTICATION_REFRESH_TOKEN = BASE_URL + "/get-refresh-token";
    public static final String GET_URL_WEB_VIEW = BASE_URL + "/get-url";
}
