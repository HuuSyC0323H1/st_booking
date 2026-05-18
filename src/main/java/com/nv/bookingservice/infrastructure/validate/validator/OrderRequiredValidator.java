package com.nv.bookingservice.infrastructure.validate.validator;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;
import com.nv.bookingservice.api.view.product.PackageSurchargeView;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.Message;
import com.nv.bookingservice.infrastructure.validate.OrderRequired;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.ObjectUtils;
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
            
            boolean orderHasError = false;

            if (order.getProductType() == null || StringUtils.isBlank(order.getProductType().getCode())) {
                context.buildConstraintViolationWithTemplate(Message.PRODUCT_TYPE_IS_REQUIRED)
                        .addPropertyNode(Constant.KeyAvailable.ORDERS)
                        .inIterable().atIndex(orderIndex)
                        .addPropertyNode("productType")
                        .addConstraintViolation();
                orderHasError = true;
            }

            orderHasError = validateNumber(context, orderIndex, orderHasError, order.getProductId(), Message.PRODUCT_ID_IS_REQUIRED, "productId");

            orderHasError = validateString(context, orderIndex, orderHasError, order.getProductName(), Message.PRODUCT_NAME_IS_REQUIRED, "productName");
            orderHasError = validateString(context, orderIndex, orderHasError, order.getThumbnail(), Message.THUMBNAIL_IS_REQUIRED, "thumbnail");
            orderHasError = validateString(context, orderIndex, orderHasError, order.getCheckInDate(), Message.CHECK_IN_DATE_IS_REQUIRED, "checkInDate");
            orderHasError = validateString(context, orderIndex, orderHasError, order.getHour(), Message.CHECK_IN_DATE_IS_REQUIRED, "hour");

            orderHasError = validateNumber(context, orderIndex, orderHasError, order.getPackageId(), Message.PACKAGE_ID_IS_REQUIRED, "packageId");

            orderHasError = validateString(context, orderIndex, orderHasError, order.getPackageName(), Message.PACKAGE_IS_REQUIRED, "packageName");

            orderHasError = validateNumber(context, orderIndex, orderHasError, order.getTimeDay(), Message.TIME_DAY_IS_REQUIRED, "timeDay");
            orderHasError = validateNumber(context, orderIndex, orderHasError, order.getTimeNight(), Message.TIME_NIGHT_IS_REQUIRED, "timeNight");

            orderHasError = validateList(context, orderIndex, orderHasError, order.getTickets(), Message.TICKET_IS_REQUIRED, Constant.KeyAvailable.TICKET_LIST);

            orderHasError = validateInTicket(context, orderHasError, order, orderIndex);

            orderHasError = validateList(context, orderIndex, orderHasError, order.getSurcharges(), Message.SURCHARGE_IS_REQUIRED, Constant.KeyAvailable.SURCHARGES);

            orderHasError = validateInSurcharges(context, orderHasError, order, orderIndex);

            if (orderHasError) {
                hasError = true;
            }
        }

        return !hasError;
    }

    private <T> boolean validateList(ConstraintValidatorContext context, int index, boolean orderHasError, List<T> t, String message, String field) {
        if (!orderHasError && (ObjectUtils.isEmpty(t))) {
            context.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(Constant.KeyAvailable.ORDERS)
                    .inIterable().atIndex(index)
                    .addPropertyNode(field)
                    .addConstraintViolation();
            return true;
        }
        return false;
    }

    private boolean validateString(ConstraintValidatorContext context, int index, boolean orderHasError, String valueField, String message, String field) {
        if (!orderHasError && (StringUtils.isBlank(valueField))) {
            context.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(Constant.KeyAvailable.ORDERS)
                    .inIterable().atIndex(index)
                    .addPropertyNode(field)
                    .addConstraintViolation();
            return true;
        }
        return false;
    }

    private <T> boolean validateNumber(ConstraintValidatorContext context, int index, boolean orderHasError, T valueField, String message, String field) {
        if (!orderHasError && (ObjectUtils.isEmpty(valueField))) {
            context.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(Constant.KeyAvailable.ORDERS)
                    .inIterable().atIndex(index)
                    .addPropertyNode(field)
                    .addConstraintViolation();
            return true;
        }
        return false;
    }

    private boolean validateInTicket(ConstraintValidatorContext context, boolean orderHasError, CreateBookingForm.Order order, int orderIndex) {
        if (!orderHasError) {
            boolean needFullInfo =
                    !List.of(Constant.ProductType.TICKET, Constant.ProductType.SPA)
                            .contains(order.getProductType().getCode());

            for (int index = 0; index < order.getTickets().size(); index++) {
                var member = order.getTickets().get(index);

                orderHasError |= validateTicket(
                        context, orderIndex, index, member, needFullInfo
                );
            }
        }
        return orderHasError;
    }

    private boolean validateTicket(ConstraintValidatorContext context,
            int orderIndex, int ticketIndex, CreateBookingForm.Ticket member, boolean needFullInfo) {
        boolean error = false;

        error |= checkBlank(context, orderIndex, ticketIndex,
                member.getClassify(), "classify", Message.CLASSIFY_IS_REQUIRED, Constant.KeyAvailable.TICKET_LIST);

        error |= checkNull(context, orderIndex, ticketIndex,
                member.getIdClassify(), "idClassify", Message.ID_CLASSIFY_IS_REQUIRED, Constant.KeyAvailable.TICKET_LIST);

        error |= checkNull(context, orderIndex, ticketIndex,
                member.getQuantity(), "quantity", Message.QUANTITY_IS_REQUIRED, Constant.KeyAvailable.TICKET_LIST);

        if (needFullInfo) {
            error |= checkBlank(context, orderIndex, ticketIndex,
                    member.getFirstName(), "firstName", Message.FIRSTNAME_IS_REQUIRED, Constant.KeyAvailable.TICKET_LIST);

            error |= checkBlank(context, orderIndex, ticketIndex,
                    member.getLastName(), "lastName", Message.LASTNAME_IS_REQUIRED, Constant.KeyAvailable.TICKET_LIST);

            error |= checkBlank(context, orderIndex, ticketIndex,
                    member.getDateOfBirth(), "dateOfBirth", Message.BIRTHDATE_IS_REQUIRED, Constant.KeyAvailable.TICKET_LIST);
        }
        return error;
    }

    private boolean validateInSurcharges(ConstraintValidatorContext context, boolean orderHasError, CreateBookingForm.Order order, int orderIndex) {
        if (!orderHasError) {
            for (int index = 0; index < order.getSurcharges().size(); index++) {
                var member = order.getSurcharges().get(index);

                orderHasError |= validateSurcharges(
                        context, orderIndex, index, member
                );
            }
        }
        return orderHasError;
    }

    private boolean validateSurcharges(ConstraintValidatorContext context, int orderIndex, int ticketIndex, PackageSurchargeView.SurchargeChildView member) {
        boolean error = false;

        error |= checkNull(context, orderIndex, ticketIndex,
                member.getId(), "id", Message.CLASSIFY_IS_REQUIRED, Constant.KeyAvailable.SURCHARGES);

        error |= checkNull(context, orderIndex, ticketIndex,
                member.getSurchargeId(), "surchargeId", Message.ID_CLASSIFY_IS_REQUIRED, Constant.KeyAvailable.SURCHARGES);

        error |= checkBlank(context, orderIndex, ticketIndex,
                member.getSurchargeName(), "surchargeName", Message.QUANTITY_IS_REQUIRED, Constant.KeyAvailable.SURCHARGES);

        error |= checkNull(context, orderIndex, ticketIndex,
                member.getPrice(), "price", Message.QUANTITY_IS_REQUIRED, Constant.KeyAvailable.SURCHARGES);

        return error;
    }

    private boolean checkBlank(
            ConstraintValidatorContext context, int orderIndex, int ticketIndex,
            String value, String field, String message, String node) {
        if (StringUtils.isBlank(value)) {
            buildViolation(context, orderIndex, ticketIndex, field, message, node);
            return true;
        }
        return false;
    }

    private boolean checkNull( ConstraintValidatorContext context, int orderIndex, int ticketIndex,
            Object value, String field, String message, String node ) {
        if (value == null) {
            buildViolation(context, orderIndex, ticketIndex, field, message, node);
            return true;
        }
        return false;
    }

    private void buildViolation( ConstraintValidatorContext context, int orderIndex, int ticketIndex, String field, String message, String node ) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(Constant.KeyAvailable.ORDERS)
                .inIterable().atIndex(orderIndex)
                .addPropertyNode(node)
                .inIterable().atIndex(ticketIndex)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
