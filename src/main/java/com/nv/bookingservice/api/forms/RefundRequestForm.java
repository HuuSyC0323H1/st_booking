package com.nv.bookingservice.api.forms;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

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
    private Double totalRefund;
    private List<PackageRefund> packageRefundList;
    private String refundReason;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PackageRefund {
        private Long packageId;
        private String packageName;
        private List<TicketRefund> ticketRefundList;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TicketRefund {
        private Long idClassify;
        private String classify;
        private Long quantity;
        private Double refundAmount;
        private List<String> dateOfBirthMemberRefundList;
    }
}
