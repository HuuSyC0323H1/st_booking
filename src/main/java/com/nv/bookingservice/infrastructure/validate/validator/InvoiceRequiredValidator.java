package com.nv.bookingservice.infrastructure.validate.validator;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.infrastructure.validate.InvoiceRequired;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class InvoiceRequiredValidator implements ConstraintValidator<InvoiceRequired, CreateBookingForm> {

    @Override
    public boolean isValid(CreateBookingForm dto, ConstraintValidatorContext context) {

        return true;
    }
}
