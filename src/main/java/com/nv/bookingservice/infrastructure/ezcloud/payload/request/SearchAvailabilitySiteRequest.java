package com.nv.bookingservice.infrastructure.ezcloud.payload.request;

import lombok.Data;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/21/2025 - 5:47 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class SearchAvailabilitySiteRequest {
    private String keyword;
    private Integer keywordType;
    private List<Integer> siteIds;
    private List<Double> prices;
    private List<Integer> types;
    private String lang;
    private Integer size;
    private Integer page;
    private Integer orderBy;
}
