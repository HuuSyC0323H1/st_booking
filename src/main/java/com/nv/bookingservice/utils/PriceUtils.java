package com.nv.bookingservice.utils;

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

    public static double removeMakeupPrice(double markedUpPrice, String percentString) {
        if (percentString == null || percentString.isEmpty()) return markedUpPrice;
        try {
            BigDecimal percent = new BigDecimal(percentString).divide(BigDecimal.valueOf(100));
            BigDecimal price = BigDecimal.valueOf(markedUpPrice);
            BigDecimal basePrice = price.divide(BigDecimal.ONE.add(percent), 2, RoundingMode.HALF_UP);
            return basePrice.doubleValue();
        } catch (NumberFormatException e) {
            return markedUpPrice;
        }
    }

    public static PriceUtils createPriceUtils() {
        return new PriceUtils();
    }
}
