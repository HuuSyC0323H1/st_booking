package com.nv.bookingservice.infrastructure.validate;

import com.nv.bookingservice.infrastructure.validate.validator.UpPointValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UpPointValidator.class)
public @interface UpPointRequired {
    String message() default "Member is required";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}