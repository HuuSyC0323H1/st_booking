package com.nv.bookingservice.infrastructure.constants;

public class Message {
    private Message() {
        throw new UnsupportedOperationException("Cannot instantiate utility class");
    }

    public static final String NOT_EMPTY = "NOT_EMPTY";
    public static final String NOT_NULL = "NOT_NULL";

    public static final String ADDRESS_IS_REQUIRED = "ADDRESS_IS_REQUIRED";

    public static final String CHECK_IN_DATE_IS_REQUIRED = "CHECK_IN_DATE_IS_REQUIRED";
    public static final String CHECK_IN_TIME_IS_REQUIRED = "CHECK_IN_TIME_IS_REQUIRED";
    public static final String CITY_IS_REQUIRED = "Tỉnh/Thành phố điểm đón chưa được chọn";
    public static final String CHANNEL = "CHANNEL_NOT_NULL";
    public static final String CUSTOMER_IS_REQUIRED = "CUSTOMER_IS_REQUIRED";
    public static final String CUSTOMER_FIRSTNAME_IS_REQUIRED = "CUSTOMER_FIRSTNAME_IS_REQUIRED";
    public static final String CUSTOMER_LASTNAME_IS_REQUIRED = "CUSTOMER_LASTNAME_IS_REQUIRED";
    public static final String CUSTOMER_EMAIL_IS_REQUIRED = "CUSTOMER_EMAIL_IS_REQUIRED";
    public static final String CUSTOMER_PHONE_IS_REQUIRED = "CUSTOMER_PHONE_IS_REQUIRED";
    public static final String CUSTOMER_CARD_NUMBER_IS_REQUIRED = "CUSTOMER_CARD_NUMBER_IS_REQUIRED";
    public static final String CLASSIFY_IS_REQUIRED = "CLASSIFY_IS_REQUIRED";

    public static final String BIRTHDATE_IS_REQUIRED = "BIRTHDATE_IS_REQUIRED";

    public static final String FIRSTNAME_IS_REQUIRED = "FIRSTNAME_IS_REQUIRED";

    public static final String LATITUDE_IS_REQUIRED = "LATITUDE_IS_REQUIRED";
    public static final String LONGITUDE_IS_REQUIRED = "LONGITUDE_IS_REQUIRED";
    public static final String LASTNAME_IS_REQUIRED = "LASTNAME_IS_REQUIRED";

    public static final String REQUEST_INVOICE = "REQUEST_INVOICE_NOT_NULL";
    public static final String TOTAL_AMOUNT = "TOTAL_AMOUNT_NOT_NULL";

    public static final String PAYMENT_AMOUNT = "PAYMENT_AMOUNT_NOT_NULL";
    public static final String PAYMENT_GATEWAY_CODE = "PAYMENT_GATEWAY_CODE_NOT_NULL";
    public static final String PAYMENT_RETURN_URL = "PAYMENT_RETURN_URL_NOT_NULL";
    public static final String PAYMENT_METHOD = "PAYMENT_METHOD_NOT_NULL";
    public static final String PACKAGE_ID_IS_REQUIRED = "PACKAGE_ID_IS_REQUIRED";
    public static final String PACKAGE_IS_REQUIRED = "PACKAGE_IS_REQUIRED";
    public static final String PRODUCT_TYPE_IS_REQUIRED = "PRODUCT_TYPE_IS_REQUIRED";
    public static final String PRODUCT_ID_IS_REQUIRED = "PRODUCT_ID_IS_REQUIRED";
    public static final String PRODUCT_NAME_IS_REQUIRED = "PRODUCT_NAME_IS_REQUIRED";
    public static final String PICK_UP_METHOD_IS_REQUIRED = "PICK_UP_METHOD_IS_REQUIRED";

    public static final String THUMBNAIL_IS_REQUIRED = "THUMBNAIL_IS_REQUIRED";
    public static final String TIME_DAY_IS_REQUIRED = "TIME_DAY_IS_REQUIRED";
    public static final String TIME_NIGHT_IS_REQUIRED = "TIME_NIGHT_IS_REQUIRED";
    public static final String TICKET_IS_REQUIRED = "TICKET_IS_REQUIRED";

    public static final String ORDER_IS_REQUIRED = "ORDER_IS_REQUIRED";

    public static final String QUANTITY_IS_REQUIRED = "QUANTITY_IS_REQUIRED";

    public static final String ID_CLASSIFY_IS_REQUIRED = "ID_CLASSIFY_IS_REQUIRED";

    public static final String NOT_FOUND = "NOT_FOUND";

    public static final String SURCHARGE_IS_REQUIRED = "SURCHARGE_IS_REQUIRED";

    public static final String WARD_IS_REQUIRED = "Xã/phường điểm đón chưa được chọn";
}
