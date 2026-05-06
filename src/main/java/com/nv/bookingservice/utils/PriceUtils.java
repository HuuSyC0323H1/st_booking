package com.nv.bookingservice.utils;

import com.nv.bookingservice.api.forms.ticket.CreateBookingForm;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author Tieppv
 * @date 10/30/2025 - 8:21 AM
 * Description:
 */
public class PriceUtils {
    private PriceUtils() {
    }

    public static double addMakeupPrice(double basePrice, String percentString) {
        if (percentString == null || percentString.isEmpty()) return basePrice;

        try {
            BigDecimal percent = new BigDecimal(percentString).divide(BigDecimal.valueOf(100));
            BigDecimal price = BigDecimal.valueOf(basePrice);

            BigDecimal newPrice = price.add(price.multiply(percent));

            newPrice = newPrice.setScale(1, RoundingMode.HALF_UP);


            return newPrice.doubleValue();
        } catch (NumberFormatException e) {
            return basePrice;
        }
    }

    public static BigDecimal removeMakeupPrice(BigDecimal markedUpPrice, String percentString) {
        if (percentString == null || percentString.isEmpty()) return markedUpPrice;
        try {
            BigDecimal percent = new BigDecimal(percentString).divide(BigDecimal.valueOf(100));
            return markedUpPrice.divide(BigDecimal.ONE.add(percent), 2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return markedUpPrice;
        }
    }

    public static BigDecimal getDiscount(CreateBookingForm.Coupon coupon, BigDecimal currentAmount) {
        if (coupon == null || currentAmount == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal discount = BigDecimal.ZERO;

        BigDecimal min = coupon.getMinimumVoucherConditions() != null
                ? coupon.getMinimumVoucherConditions()
                : BigDecimal.ZERO;

        BigDecimal max = coupon.getMaximumDiscount();

        boolean isValidMin = currentAmount.compareTo(min) >= 0;
        boolean isValidMax = (max == null || max.compareTo(BigDecimal.ZERO) == 0);

        if ("DISCOUNT_AMOUNT".equals(coupon.getType())) {
            discount = coupon.getDiscount();
        } else {
            if (isValidMin) {
                if (isValidMax) {
                    discount = currentAmount
                            .multiply(coupon.getDiscount())
                            .divide(BigDecimal.valueOf(100));
                } else {
                    discount = coupon.getMaximumDiscount();
                }
            }
        }
        if (discount.compareTo(currentAmount) > 0) {
            discount = currentAmount;
        }
        return discount;
    }
}
