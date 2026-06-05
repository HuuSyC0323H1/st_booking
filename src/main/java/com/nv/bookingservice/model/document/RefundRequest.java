package com.nv.bookingservice.model.document;

import lombok.Data;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author Tieppv
 * @date 5/16/2026 - 10:28 AM
 * Description:
 */
@Data
@Document("refund_requests")
public class RefundRequest {
    @MongoId
    private String id;

    @Indexed(unique = true)
    @Field("request_code")
    private String requestCode;

    @Field("order_code")
    private String orderCode;

    @Field("refund_bank_name")
    private String refundBankName;

    @Field("refund_bank_branch")
    private String refundBankBranch;

    @Field("refund_bank_account_number")
    private String refundBankAccountNumber;

    @Field("refund_bank_account_name")
    private String refundBankAccountName;

    @Field("more_info")
    private Map<String, Object> moreInfo;

//    @Field("joint_tour_children_quantity")
//    private Integer jointTourChildrenQuantity;
//
//    @Field("joint_tour_adult_quantity")
//    private Integer jointTourAdultQuantity;
//
//    @Field("joint_tour_amount")
//    private Double jointTourAmount;
//
//    @Field("group_tour_children_quantity")
//    private Integer groupTourChildrenQuantity;
//
//    @Field("group_tour_adult_quantity")
//    private Integer groupTourAdultQuantity;
//
//    @Field("group_tour_amount")
//    private Double groupTourAmount;

    @Field("refund_amount")
    private Double refundAmount;

    @Field("transaction_code")
    private String transactionCode;

    @Field("transaction_info")
    private String transactionInfo;

    @Field("created_at")
    private LocalDateTime createdAt;

    @Field("status")
    private Integer status;

    @Field("updated_at")
    private LocalDateTime updatedAt;
}
