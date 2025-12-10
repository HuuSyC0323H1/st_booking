package com.nv.bookingservice.infrastructure.constants;

import java.io.Serializable;

public enum ErrorCode implements Serializable {
    SUCCESS,
    ERRORS,
    TOKEN_INVALID,
    CHECKSUM_INVALID,

    //BOOKING
    MISS_PARAM,
    ERROR_FAKE,

    //MONFEE_CHARGE
    REQUEST_STARTDATE_INVALID,
    REQUEST_ENDDATE_INVALID,

    //Wow
    TICKET_STATUS_NOT_SUPPORT,

    //NOT_FOUND
    ACCOMMODATION_NOT_FOUND,
    BOOKING_NOT_FOUND,

    //Booking Business Exception
    INVALID_DISCOUNT,
    ROOM_NOT_AVAILABLE,

    ESIM_NOT_FOUND,
    CANNOT_GENERATE_ORDER_CODE,
    ITEM_ORDER_EMPTY,
    ORDER_NOT_FOUND,
    CAN_NOT_GET_USER,
    CAN_NOT_MAKE_PAYMENT_URL,
    PACKAGE_NOT_FOUND
}
