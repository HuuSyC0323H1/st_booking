package com.nv.bookingservice.api.view.product;
import lombok.Data;
import java.util.List;
@Data
public class MerchantSearchData {
    private Integer currentPage;
    private Integer size;
    private Integer totalPages;
    private Long totalElements;
    private List<MerchantSearchItem> data;
}

