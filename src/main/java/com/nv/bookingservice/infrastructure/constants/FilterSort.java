package com.nv.bookingservice.infrastructure.constants;

import lombok.Getter;

@Getter
public enum FilterSort {
    PRIORITIZE(1, "PRIORITIZE"),
    POPULARITY(2, "POPULARITY"),
    LOWEST(3, "LOWEST PRICE"),
    HIGHEST(4, "HIGHEST PRICE"),
    BEST_REVIEW(5, "BEST REVIEW"),
    DISTANCE_CENTER (6, "DISTANCE CENTER"),
    SMARTTRAVEL_RECOMMEND(7, "SMARTTRAVEL RECOMMEND");

    private final Integer id;

    private final String value;

    FilterSort(Integer id, String value) {
        this.id = id;
        this.value = value;
    }
}
