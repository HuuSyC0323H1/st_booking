package com.nv.bookingservice.api.forms.ticket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nv.bookingservice.api.view.product.PackageSurchargeView;
import com.nv.bookingservice.api.view.product.ProductTypeView;
import com.nv.bookingservice.infrastructure.constants.Message;
import com.nv.bookingservice.infrastructure.validate.CustomerRequired;
import com.nv.bookingservice.infrastructure.validate.InvoiceRequired;
import com.nv.bookingservice.infrastructure.validate.OrderRequired;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Tieppv
 * @date 10/22/2025 - 5:30 AM
 * Description:
 */
@SuppressWarnings("java:S1068")
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@InvoiceRequired
@OrderRequired
@CustomerRequired
public class CreateBookingForm implements CreatePayment {
    private Integer siteId;
    @NotBlank(message = Message.NOT_EMPTY)
    private String type;              //  TICKET: đặt vé ezCloud theo siteId       PRODUCT:  đặt vé dịch vụ theo productId
    private String checkInDate;       // ngày sử dụng dịch vụ
    private String lang;
    private String currency;
    private String bookingName;
    private String note;

    @Valid
    private Customer customer;                   // Thông tin người đặt dịch vụ
    private List<Ticket> tickets;
    private List<Order> orders;
    @NotNull(message = Message.REQUEST_INVOICE)
    private Boolean requestInvoice;              // false: Mặc đinh xuất hóa đơn về người đặt vé  |  true: Yêu cầu xuất hóa đơn về công ty
    private Invoice invoice;                     // Thông tin công ty để xuất hóa đơn
    private List<Coupon> coupons;
    @NotNull(message = Message.TOTAL_AMOUNT)
    private BigDecimal totalAmount;
    @NotNull(message = Message.PAYMENT_AMOUNT)
    private BigDecimal paymentAmount;
    @NotBlank(message = Message.PAYMENT_METHOD)
    private String paymentMethod;
    @NotBlank(message = Message.PAYMENT_GATEWAY_CODE)
    private String paymentGatewayCode;
    private String paymentReturnUrl;
    @NotBlank(message = Message.CHANNEL)
    private String channel;                // WEB || APP
    private String group;
    private Boolean isConfirm;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Customer {
        private String name;
        private String firstName;
        private String lastName;
        private String phone;
        private String email;
        private String dateOfBirth;
        private String country;
        private String idCardNumber;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CancelInfo {
        private String reason;
        private String requestDate;
        private String type;
        private String idUserRequest;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Order {
        private Long productId;                 // Đinh danh dịch vụ
        private String productName;            // Tên dịch vụ
        private String thumbnail;               // Ảnh thambnail dịch vụ
        private ProductTypeView productType;    // loại dịch vụ
        private String checkInDate;             // ngày sử dụng dịch vụ
        private String hour;                    // giờ sử dụng dịch vụ
        private Integer timeDay;
        private Integer timeNight;
        private List<Location> locations;
        private Long packageId;                 // Đinh danh gói dịch vụ
        private String packageName;             // Tên gói dịch vụ
        private String packageCode;             // Mã gói dịch vụ
        private Integer ticketBookingDeadline;  // Hạn tối đa để được đặt vé tính theo ngày
        private List<PackageSurchargeView.SurchargeChildView> surcharges;     // Thông tin phụ phí dịch vụ
        private List<Ticket> tickets;
        private String note;
        private Boolean isRate;               // true: Cho phép đánh giá dịch vụ sau khi hoàn thành
        private String cancelUnit;
        private Integer cancelDuration;
        private String quantityTicketsText;

        public Boolean getRate() {
            return isRate != null && isRate;
        }

        public void setRate(Boolean rate) {
            isRate = rate != null && rate;
        }
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Ticket {
        private String serviceGroupTitle;
        private String serviceGroupId;
        private String serviceRateId;
        private String title;
        private Integer quantity;
        private Long idClassify;
        private String classify;
        private BigDecimal price;
        private BigDecimal platformFee;
        private Integer platformUnit;
        private Integer pricingMethod;
        private Integer supplierId;
        private String note;
        private String firstName;
        private String lastName;
        private String dateOfBirth;
    }

    // Thông tin xuất hóa đơn
    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Invoice {
        @NotBlank(message = Message.NOT_EMPTY)
        private String address;
        @NotBlank(message = Message.NOT_EMPTY)
        private String companyName;
        @NotBlank(message = Message.NOT_EMPTY)
        private String taxCode;
        private String buyerName;
        @NotBlank(message = Message.NOT_EMPTY)
        private String email;
        @NotNull(message = Message.NOT_NULL)
        private Integer type;        // 0: Doanh nghiệp        1: Cá nhân
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Coupon {
        private Long id;
        private String code;
        private String type; // DISCOUNT_PERCENT - DISCOUNT_AMOUNT
        private BigDecimal discount;
        private BigDecimal minimumVoucherConditions;
        private BigDecimal maximumDiscount;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Location {
        private String id;
        private String idLocation;           // id địa điểm lớn | nhỏ được gắn vào dịch vụ
        private String name;                 // tên địa điểm lớn | nhỏ được gắn vào dịch vụ
        private Boolean isPlace;                 // tên địa điểm lớn | nhỏ được gắn vào dịch vụ
        private String regionId;                 // id địa điểm lớn
        private String regionName;                 // tên địa điểm lớn
    }
}
