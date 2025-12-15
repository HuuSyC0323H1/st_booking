package com.nv.bookingservice.api.view.ticket;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Tieppv
 * @date 10/22/2025 - 6:22 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Data
public class TicketBookingDetailView {
    private String bookingCode;
    private String bookingRefCode;
    private String bookingStatus;
    private String createdDate;
    private Integer siteId;
    private String checkInDate;
    private String lang;
    private String currency;
    private String bookingName;
    private String note;
    private CreateBookingForm.Customer customer;
    private List<Line> lines;
    private Double paymentAmount;
    private Double totalAmount;
    private Boolean issuedTicket;
    private List<PaymentPolicy> paymentPolicies;
    private List<CancellationPolicy> cancellationPolicies;
    private List<PaymentLog> paymentLogs;
    private Boolean requestInvoice;
    private CreateBookingForm.Invoice invoice;
    private String hashCode;

    @Getter
    @Setter
    public static final class Line {
        private Integer lineType;
        private String title;
        private String description;
        private String serviceRateId;
        private String serviceGroupId;
        private String serviceGroupTitle;
        private String serviceGroupDescription;
        private Double unitPrice;
        private Integer quantity;
        private Double lineTotal;
    }

    @Getter
    @Setter
    public static final class PaymentPolicy {
        private String date;
        private Double amount;
    }

    @Getter
    @Setter
    public static final class CancellationPolicy {
        private String date;
        private Double amount;
    }

    @Getter
    @Setter
    public static final class PaymentLog {
        private Double amount;
        private String paymentMethod;
        private String transactionNo;
        private String transactionDate;
        private String note;
    }

}
