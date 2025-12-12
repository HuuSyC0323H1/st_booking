package com.nv.bookingservice.api.view;

import lombok.Data;

/**
 * @author Tieppv
 * @date 8/8/2025 - 10:45 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class PartnerView {
    private Long id;
    private String type;
    private String name;
    private String code;
    private Integer status;
    private String logoUrl;
    private String redirectUrl;
}
