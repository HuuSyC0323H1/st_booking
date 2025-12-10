package com.nv.bookingservice.model.document;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author Tieppv
 * @date 5/30/2025 - 9:48 AM
 * Description:
 */
@Data
@Accessors(chain = true)
public class Customer {
    private String name;
    private String phoneNumber;
    private String email;
}
