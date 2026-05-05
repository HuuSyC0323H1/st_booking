package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
public enum BookingServiceStatus {

    PENDING(0),
    IN_PROGRESS(1),
    COMPLETED(2);

    private final int code;

    BookingServiceStatus(int code) {
        this.code = code;
    }

    private static final Map<Integer, BookingServiceStatus> MAP =
            Arrays.stream(values())
                    .collect(Collectors.toMap(BookingServiceStatus::getCode, s -> s));

    public static BookingServiceStatus fromValue(Integer code) {
        return code == null ? null : MAP.get(code);
    }

    public String getDisplayName(String serviceType) {
        return switch (serviceType) {
            case "TICKET", "SPA" -> switch (this) {
                case PENDING -> "Chờ xuất vé";
                case IN_PROGRESS -> "Đã xuất vé";
                case COMPLETED -> "Hoàn thành";
            };
            default -> switch (this) {
                case PENDING -> "Chờ xuất hành";
                case IN_PROGRESS -> "Đang khởi hành";
                case COMPLETED -> "Hoàn thành";
            };
        };
    }

}
