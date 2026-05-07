package com.nv.bookingservice.infrastructure.validate.validator;

import com.nv.bookingservice.api.forms.product.ProductPackageUpPointForm;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.Message;
import com.nv.bookingservice.infrastructure.validate.UpPointRequired;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class UpPointValidator implements ConstraintValidator<UpPointRequired, List<ProductPackageUpPointForm>> {

    @Override
    public boolean isValid(List<ProductPackageUpPointForm> dto, ConstraintValidatorContext context) {
        context.disableDefaultConstraintViolation();
        boolean hasError = false;

        for (int i = 0; i < dto.size(); i++) {
            hasError |= validateUpPoint(dto.get(i), i, context);
        }

        return !hasError;
    }

    private boolean validateUpPoint(ProductPackageUpPointForm upPoint, int index, ConstraintValidatorContext context) {

        boolean hasError = false;

        hasError |= validateField(ObjectUtils.isEmpty(upPoint.getAddress()), Message.ADDRESS_IS_REQUIRED, "address", index, context);

        hasError |= validateField(ObjectUtils.isEmpty(upPoint.getCheckInTime()), Message.CHECK_IN_TIME_IS_REQUIRED, "checkInTime", index, context);

        hasError |= validateField(ObjectUtils.isEmpty(upPoint.getCity()), Message.CITY_IS_REQUIRED, "city", index, context);

        hasError |= validateField(ObjectUtils.isEmpty(upPoint.getWard()), Message.WARD_IS_REQUIRED, "ward", index, context);

        hasError |= validateField(ObjectUtils.isEmpty(upPoint.getLatitude()), Message.LATITUDE_IS_REQUIRED, "latitude", index, context);

        hasError |= validateField(ObjectUtils.isEmpty(upPoint.getLongitude()), Message.LONGITUDE_IS_REQUIRED, "longitude", index, context);

        hasError |= validateField(ObjectUtils.isEmpty(upPoint.getPickupMethod()), Message.PICK_UP_METHOD_IS_REQUIRED, "pickupMethod", index, context);

        return hasError;
    }

    private boolean validateField(boolean invalid, String message, String field, int index, ConstraintValidatorContext context) {

        if (!invalid) {
            return false;
        }

        context.buildConstraintViolationWithTemplate(message).addPropertyNode(Constant.KeyAvailable.UP_POINTS).inIterable().atIndex(index).addPropertyNode(field).addConstraintViolation();

        return true;
    }
}
