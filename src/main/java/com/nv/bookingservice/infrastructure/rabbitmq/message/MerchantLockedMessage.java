package com.nv.bookingservice.infrastructure.rabbitmq.message;
import lombok.Data;
@Data
public class MerchantLockedMessage {
    private String uuidAccount;
    private Integer status;
}
