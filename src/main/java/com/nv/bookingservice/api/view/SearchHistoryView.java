package com.nv.bookingservice.api.view;

import lombok.Data;

/**
 * @author Tieppv
 * @date 11/12/2025 - 4:20 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class SearchHistoryView {
    private String id;
    private String userId;
    private String keyword;
    private String searchType;
}
