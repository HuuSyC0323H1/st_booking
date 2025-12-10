package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

/**
 * @author Tieppv
 * @date 6/6/2025 - 9:12 AM
 * Description:
 */
@Getter
public enum OrderInfo {
    ESIM("ĐƠN HÀNG MUA ESIM", "ESIM SỐ: {0}");

    private String title;
    private String content;

    OrderInfo(String title, String content) {
        this.title = title;
        this.content = content;
    }
}
