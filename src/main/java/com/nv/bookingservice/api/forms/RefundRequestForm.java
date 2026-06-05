package com.nv.bookingservice.api.forms;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author Tieppv
 * @date 5/15/2026 - 11:14 AM
 * Description:
 */
@Data
public class RefundRequestForm {
    private String orderCode;
    private String refundBankName;
    private String refundBankBranch;
    private String refundBankAccountNumber;
    private String refundBankAccountName;
    private Integer jointTourChildrenQuantity;
    private Integer jointTourAdultQuantity;
    private Double jointTourAmount;
    private Integer groupTourChildrenQuantity;
    private Integer groupTourAdultQuantity;
    private Double groupTourAmount;
//    private LocalDateTime refundDate;
}
