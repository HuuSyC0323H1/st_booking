package com.nv.bookingservice.api.view.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileBookingOrderView {

    private String url;

    private String name;

    private String uuidAccount;

    private String nameUpload;

    private LocalDateTime createdAt;

    private String size;

    private Boolean canDelete;
}
