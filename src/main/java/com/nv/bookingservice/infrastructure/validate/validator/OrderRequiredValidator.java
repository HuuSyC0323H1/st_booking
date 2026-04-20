package com.nv.bookingservice.infrastructure.validate.validator;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.Message;
import com.nv.bookingservice.infrastructure.validate.OrderRequired;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class OrderRequiredValidator implements ConstraintValidator<OrderRequired, CreateBookingForm> {

    @Override
    public boolean isValid(CreateBookingForm dto, ConstraintValidatorContext context) {

        if (Constant.ProductType.TICKET.equals(dto.getType())) {
            return true;
        }

        if (dto.getOrders() == null || dto.getOrders().isEmpty()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(Message.ORDER_IS_REQUIRED)
                    .addPropertyNode(Constant.KeyAvailable.ORDERS)
                    .addConstraintViolation();
            return false;
        }

        context.disableDefaultConstraintViolation();
        boolean hasError = false;

        for (int orderIndex = 0; orderIndex < dto.getOrders().size(); orderIndex++) {
            var order = dto.getOrders().get(orderIndex);

            if (order.getProductType() == null || StringUtils.isBlank(order.getProductType().getCode())) {
                context.buildConstraintViolationWithTemplate(Message.PRODUCT_TYPE_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("productType")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            if (order.getProductId() == null) {
                context.buildConstraintViolationWithTemplate(Message.PRODUCT_ID_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("productId")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            if (StringUtils.isBlank(order.getProductName())) {
                context.buildConstraintViolationWithTemplate(Message.PRODUCT_NAME_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("productName")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            if (StringUtils.isBlank(order.getThumbnail())) {
                context.buildConstraintViolationWithTemplate(Message.THUMBNAIL_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("thumbnail")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            if (StringUtils.isBlank(order.getCheckInDate())) {
                context.buildConstraintViolationWithTemplate(Message.CHECK_IN_DATE_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("checkInDate")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            if (StringUtils.isBlank(order.getHour())) {
                context.buildConstraintViolationWithTemplate(Message.CHECK_IN_DATE_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("hour")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            if (order.getPackageId() == null) {
                context.buildConstraintViolationWithTemplate(Message.PACKAGE_ID_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("packageId")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            if (StringUtils.isBlank(order.getPackageName())) {
                context.buildConstraintViolationWithTemplate(Message.PACKAGE_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("packageName")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            if (order.getTimeDay() == null) {
                context.buildConstraintViolationWithTemplate(Message.TIME_DAY_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("timeDay")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            if (order.getTimeNight() == null) {
                context.buildConstraintViolationWithTemplate(Message.TIME_NIGHT_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("timeNight")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            if (order.getTickets() == null || order.getTickets().isEmpty()) {
                context.buildConstraintViolationWithTemplate(Message.TICKET_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("tickets")
                        .addConstraintViolation();
                hasError = true;
                continue;
            }

            boolean needFullInfo =
                    !List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA)
                            .contains(order.getProductType().getCode());

            for (int index = 0; index < order.getTickets().size(); index++) {
                var member = order.getTickets().get(index);

                hasError |= validateTicket(
                        context, orderIndex, index, member, needFullInfo
                );
            }
        }

        return !hasError;
    }

    private boolean validateTicket(ConstraintValidatorContext context,
            int orderIndex, int ticketIndex, CreateBookingForm.Ticket member, boolean needFullInfo) {
        boolean error = false;

        error |= checkBlank(context, orderIndex, ticketIndex,
                member.getClassify(), "classify", Message.CLASSIFY_IS_REQUIRED);

        error |= checkNull(context, orderIndex, ticketIndex,
                member.getIdClassify(), "idClassify", Message.ID_CLASSIFY_IS_REQUIRED);

        error |= checkNull(context, orderIndex, ticketIndex,
                member.getQuantity(), "quantity", Message.QUANTITY_IS_REQUIRED);

        if (needFullInfo) {
            error |= checkBlank(context, orderIndex, ticketIndex,
                    member.getFirstName(), "firstName", Message.FIRSTNAME_IS_REQUIRED);

            error |= checkBlank(context, orderIndex, ticketIndex,
                    member.getLastName(), "lastName", Message.LASTNAME_IS_REQUIRED);

            error |= checkBlank(context, orderIndex, ticketIndex,
                    member.getDateOfBirth(), "dateOfBirth", Message.BIRTHDATE_IS_REQUIRED);
        }
        return error;
    }

    private boolean checkBlank(
            ConstraintValidatorContext context, int orderIndex, int ticketIndex,
            String value, String field, String message) {
        if (StringUtils.isBlank(value)) {
            buildViolation(context, orderIndex, ticketIndex, field, message);
            return true;
        }
        return false;
    }

    private boolean checkNull( ConstraintValidatorContext context, int orderIndex, int ticketIndex,
            Object value, String field, String message ) {
        if (value == null) {
            buildViolation(context, orderIndex, ticketIndex, field, message);
            return true;
        }
        return false;
    }

    private void buildViolation( ConstraintValidatorContext context, int orderIndex, int ticketIndex, String field, String message ) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(Constant.KeyAvailable.ORDERS)
                .inIterable().atIndex(orderIndex)
                .addPropertyNode("tickets")
                .inIterable().atIndex(ticketIndex)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
