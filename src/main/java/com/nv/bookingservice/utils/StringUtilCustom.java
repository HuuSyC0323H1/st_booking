/**
 *
 */
package com.nv.bookingservice.utils;

import com.nv.bookingservice.infrastructure.config.ApplicationConfig;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.Normalizer;
import java.text.NumberFormat;

/**
 * @author NV-Dev
 *
 */
public class StringUtilCustom {
    private static final String ALPHANUM = "123456789abcdefghijkmnpqrstuvxyABCDEFGHIKLMPQFGHIJKMNPQSTUXYZ";
    private static final String UPPERCASE = "ABCDEFGHIKLMPQFGHIJKMNPQSTUXYZ";
    private static final String NUM = "0123456789";
    private static final SecureRandom SEC_RAND = new SecureRandom();

    public static String generateNumber() {
        return randomNumberic(6);
    }

    public static String generatePassword() {
        return randomNumberic(6);
    }

    public static String generateRequestIdToIcom() {
        return "NV_" + randomString(16);
    }

    public static String generateKeyAuth() {
        return randomString(16);
    }

    public static String generateKeyEncrypt() {
        return randomString(32).toUpperCase();
    }

    public synchronized static String generateCode() {
        return generateHexaCode(15);
    }

    private static String generateHexaCode(int maxLength) {
        long longVal = System.currentTimeMillis();
        int temp = maxLength - String.valueOf(longVal).length();
        if (temp > 0) {
            return longVal + randomString(temp);
        } else {
            return randomString(maxLength);
        }
    }

    public static String getString(Object... array) {
        StringBuilder sb = new StringBuilder();
        for (Object obj : array) {
            sb.append(obj == null ? "" : obj.toString());
        }
        return sb.toString();
    }

    public static String getString(String... array) {
        return String.join("", array);
    }

    public static String getStringWithConn(String conn, Object... array) {
        StringBuilder sb = new StringBuilder();
        for (Object obj : array) {
            sb.append(obj == null ? "" : obj.toString()).append(conn);
        }
        return org.apache.commons.lang3.StringUtils.chop(sb.toString());
    }

    public static String randomString(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(ALPHANUM.charAt(SEC_RAND.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }

    public static String randomNumberic(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(NUM.charAt(SEC_RAND.nextInt(NUM.length())));
        }
        return sb.toString();
    }

    public static String amountFormat(Double amount) {
        NumberFormat nf = new DecimalFormat("###,###,###");
        return nf.format(amount);
    }

    public static String mobileNumberFormat(String mobileNumber) {
        return String.join("", "0", mobileNumber.substring(2));
    }

    public static boolean isEmpty(String data) {
        return data == null || data.trim().isEmpty();
    }

    public static String formatPhoneNumber(String mobile) {
        mobile = mobile.trim();
        if (mobile.contains("+84")) mobile = mobile.replaceFirst("\\+84", "84");
        return mobile;
    }

    public static String randomStringUpperCase() {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(UPPERCASE.charAt(SEC_RAND.nextInt(UPPERCASE.length())));
        }
        return sb.toString();
    }
    public static String normalizeKeyword(String input) {
        if (input == null) return "";
        String result = input.trim();
        result = result.toLowerCase();
        result = result.replaceAll("[^a-z0-9\\s]", "");
        result = result.replaceAll("\\s+", " ");
        return result;
    }
    public static boolean isChinese(String text) {
        if (text == null) return false;
        return text.codePoints().anyMatch(code ->
                (code >= 0x4E00 && code <= 0x9FFF) ||
                        (code >= 0x3400 && code <= 0x4DBF)
        );
    }
    public static boolean hasVietnameseAccent(String text) {
        if (text == null) return false;
        return !text.equals(removeAccent(text));
    }
    public static String removeAccent(String input) {
        if (input == null) return null;
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        String noAccent = normalized.replaceAll("\\p{M}", "");
        noAccent = noAccent.replace("đ", "d")
                .replace("Đ", "D");
        return noAccent;
    }

    public static String createLinkDetailProduct(ApplicationConfig applicationConfig, String productTypeCode, Long productId) {
        String link = "";
        switch (productTypeCode) {
            case Constant.ProductType.TICKET, Constant.ProductType.SPA -> link = applicationConfig.getWebUrl() + "/services/ticket/" + productId;
            default -> link = applicationConfig.getWebUrl() + "/services/tour/" + productId;
        }
        return link;
    }

    public static void validateSizeFile(String url, String size) {
        if (!StringUtils.hasText(url) || (!size.matches("\\d+") || Long.parseLong(size) <= 0L)) {
                throw new NVException(ErrorCode.INVALID_FILE);
        }
    }

}
