package com.nv.bookingservice.api.view;

import lombok.Data;

import java.util.Map;

/**
 * @author Tieppv
 * @date 11/12/2025 - 4:30 AM
 * Description:
 */

@SuppressWarnings("java:S1068")
@Data
public class SearchStatisticView {
    private String searchType;
    private Long itemId;
    private String itemName;
    private Map<String, Object> moreInfo;
}
