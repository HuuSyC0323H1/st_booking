/**
 *
 */
package com.nv.bookingservice.infrastructure.annotation;

import com.nv.bookingservice.infrastructure.constants.Operator;

import java.lang.annotation.*;

/**
 * @author NV-Dev
 *
 */
@Documented
@Target({ElementType.FIELD}) //, ElementType.METHOD , ElementType.PACKAGE
@Retention(RetentionPolicy.RUNTIME)
public @interface Compare {
    String name() default "";

    Operator operator() default Operator.EQ;

    boolean ignore() default false;

    String restriction() default "eq";

    String orderby() default "";
}
