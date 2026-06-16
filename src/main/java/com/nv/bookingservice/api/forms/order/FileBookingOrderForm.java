package com.nv.bookingservice.api.forms.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class FileBookingOrderForm {

    private String url;

    private String name;

    private String uuidAccount;

    private LocalDateTime createdAt;

    private Boolean canDelete;

    private String size;
}
