package com.nv.bookingservice.infrastructure.validate;

import com.nv.bookingservice.infrastructure.validate.validator.CustomerRequiredValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CustomerRequiredValidator.class)
public @interface CustomerRequired {
    String message() default "Customer is required";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}