package com.nv.bookingservice.infrastructure.validate.validator;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.Message;
import com.nv.bookingservice.infrastructure.validate.CustomerRequired;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.StringUtils;

public class CustomerRequiredValidator implements ConstraintValidator<CustomerRequired, CreateBookingForm> {

    @Override
    public boolean isValid(CreateBookingForm dto, ConstraintValidatorContext context) {

        if (Constant.ProductType.TICKET.equals(dto.getType())) {
            return true;
        }

        context.disableDefaultConstraintViolation();

        var customer = dto.getCustomer();
        if (customer == null) {
            context.buildConstraintViolationWithTemplate(Message.CUSTOMER_IS_REQUIRED)
                    .addPropertyNode(Constant.KeyAvailable.CUSTOMER_KEY)
                    .addConstraintViolation();
            return false;
        }

        if (StringUtils.isBlank(customer.getFirstName())) {
            buildViolation(context, "firstName", Message.CUSTOMER_FIRSTNAME_IS_REQUIRED);
            return false;
        }

        if (StringUtils.isBlank(customer.getLastName())) {
            buildViolation(context, "lastName", Message.CUSTOMER_LASTNAME_IS_REQUIRED);
            return false;
        }

        if (StringUtils.isBlank(customer.getEmail())) {
            buildViolation(context, "email", Message.CUSTOMER_EMAIL_IS_REQUIRED);
            return false;
        }

        if (StringUtils.isBlank(customer.getPhone())) {
            buildViolation(context, "phone", Message.CUSTOMER_PHONE_IS_REQUIRED);
            return false;
        }

        if (StringUtils.isBlank(customer.getIdCardNumber())) {
            buildViolation(context, "idCardNumber", Message.CUSTOMER_CARD_NUMBER_IS_REQUIRED);
            return false;
        }

        return true;
    }

    private void buildViolation( ConstraintValidatorContext context, String field, String message ) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(Constant.KeyAvailable.CUSTOMER_KEY)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
