package com.nv.bookingservice.infrastructure.validate.validator;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.infrastructure.validate.InvoiceRequired;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Objects;

public class InvoiceRequiredValidator implements ConstraintValidator<InvoiceRequired, CreateBookingForm> {

    @Override
    public boolean isValid(CreateBookingForm dto, ConstraintValidatorContext context) {

        if ("TICKET".equals(dto.getType())) {
            if (dto.getSiteId() == null || dto.getSiteId() <= 0) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                                "siteId is required when type = TICKET")
                        .addPropertyNode("siteId")
                        .addConstraintViolation();
                return false;
            }
        } else {
            if (dto.getProductId() == null || dto.getProductId() <= 0) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                                "productId is required when type = PRODUCT")
                        .addPropertyNode("productId")
                        .addConstraintViolation();
                return false;
            }
        }

        if (Boolean.TRUE.equals(dto.getRequestInvoice()) && dto.getInvoice() == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            "Invoice is required when requestInvoice = true")
                    .addPropertyNode("invoice")
                    .addConstraintViolation();
            return false;
        }

        if (dto.getCoupons() != null && !dto.getCoupons().isEmpty()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            "Coupons không có phần tử null")
                    .addPropertyNode("Coupons")
                    .addConstraintViolation();
            return dto.getCoupons().stream().noneMatch(Objects::isNull);
        }
        return true;
    }
}
