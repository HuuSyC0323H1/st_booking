package com.nv.bookingservice.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.nv.bookingservice.api.forms.dto.CellDto;
import com.nv.bookingservice.infrastructure.constants.Constant;
import com.nv.bookingservice.infrastructure.constants.DistanceType;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import jakarta.servlet.http.HttpServletRequest;
import org.dhatim.fastexcel.Worksheet;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @author dupd
 */
public class Utils {
    private static final int EARTH_RADIUS_KM = 6371000;

    private static final String ALPHA_NUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public static String convertMapToJson(HashMap<String, String> stringHashMap) {
        GsonBuilder gsonMapBuilder = new GsonBuilder();
        Gson gsonObject = gsonMapBuilder.create();
        return gsonObject.toJson(stringHashMap);
    }

    public static Integer convertTicketStatus(String status) {
        return switch (status) {
            case "none_process" -> 0;
            case "processing" -> 1;
            case "processed" -> 3;
            default -> throw new NVException(ErrorCode.TICKET_STATUS_NOT_SUPPORT);
        };
    }

    public static String convertTicketStatusToString(Integer status) {
        return switch (status) {
            case 0 -> "none_process";
            case 1 -> "processing";
            case 3 -> "processed";
            default -> throw new NVException(ErrorCode.TICKET_STATUS_NOT_SUPPORT);
        };
    }

    public static String getLangCode(HttpServletRequest request) {

        if (request.getHeader("langCode") != null) {
            return request.getHeader("langCode");
        }
        if (request.getParameter("lang_code") != null) {
            return request.getParameter("lang_code");
        }
        return "vi";
    }

    public static String getTokenToHeader(HttpServletRequest httpServletRequest) {

        return httpServletRequest.getHeader("NVTRAVEL-TOKEN") != null ? httpServletRequest.getHeader("NVTRAVEL-TOKEN") : null;
    }

    public static String generateRateDescription(Double rating, String langCode) {
        if (rating == null) {
            return getLocalizedDescription("Không có đánh giá", langCode);
        }

        if (rating >= 8.0) {
            return getLocalizedDescription("Tuyệt vời", "vi");
        } else if (rating >= 6.0) {
            return getLocalizedDescription("Rất tốt", langCode);
        } else if (rating >= 4.0) {
            return getLocalizedDescription("Hài lòng", langCode);
        } else if (rating >= 2.0) {
            return getLocalizedDescription("Trung bình", langCode);
        } else {
            return getLocalizedDescription("Kém", langCode);
        }
    }

    private static String getLocalizedDescription(String description, String langCode) {
        switch (langCode) {
            case "en":
                if ("Kém".equals(description)) return "Poor";
                if ("Trung bình".equals(description)) return "Average";
                if ("Hài lòng".equals(description)) return "Satisfactory";
                if ("Rất tốt".equals(description)) return "Very good";
                if ("Tuyệt vời".equals(description)) return "Excellent";
                break;
            case "zh":
                if ("Kém".equals(description)) return "差";
                if ("Trung bình".equals(description)) return "一般";
                if ("Hài lòng".equals(description)) return "满意";
                if ("Rất tốt".equals(description)) return "很好";
                if ("Tuyệt vời".equals(description)) return "非常棒";
                break;
            default:
                return description;
        }
        return description;
    }

    public static Pageable createPageable(String[] sort, Integer page, Integer size) {
        if (page == null || page < 0) {
            page = 0; // set default value
        }
        if (size == null || size < 0) {
            size = 10;
        }
        if (sort == null || sort.length == 0) {
            return PageRequest.of(page, size);
        }

        Sort.Order[] orders = new Sort.Order[sort.length];
        for (int i = 0; i < sort.length; i++) {
            //(sort[i] is "field,asc" or "field,desc")
            String[] sortParams = sort[i].split(",");
            if (sortParams.length == 2) {
                String property = sortParams[0];
                String direction = sortParams[1].toUpperCase();
                Sort.Direction dir = Sort.Direction.fromString(direction);
                orders[i] = new Sort.Order(dir, property);
            }
        }
        return PageRequest.of(page, size, Sort.by(orders));
    }


    public static int distance(Double lat1, Double lng1, Double lat2, Double lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null ||
                Double.isNaN(lat1) || Double.isNaN(lng1) || Double.isNaN(lat2) || Double.isNaN(lng2)) {
            return 0;
        }
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lng2 - lng1);

        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.sin(dLon / 2) * Math.sin(dLon / 2) * Math.cos(lat1) * Math.cos(lat2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return (int) Math.round(EARTH_RADIUS_KM * c);
    }

    public static String getDistanceTextByLangCode(String langCode, DistanceType distanceType) {
        return switch (langCode) {
            case "vi" ->
                    distanceType == DistanceType.YOUR_WAY ? Constant.KeyAvailable.DISTANCE_TEXT_YOUR_WAY_VI : Constant.KeyAvailable.DISTANCE_TEXT;
            case "en" ->
                    distanceType == DistanceType.YOUR_WAY ? Constant.KeyAvailable.DISTANCE_TEXT_YOUR_WAY_EN : Constant.KeyAvailable.DISTANCE_TEXT_EN;
            case "zh" ->
                    distanceType == DistanceType.YOUR_WAY ? Constant.KeyAvailable.DISTANCE_TEXT_YOUR_WAY_ZH : Constant.KeyAvailable.DISTANCE_TEXT_ZH;
            default -> "";
        };
    }

    public static String formatPhone(String mobile) {
        if(mobile!= null && !mobile.isEmpty()) {
            if (!mobile.matches("^\\d+$")) {
                throw new NVException(ErrorCode.PHONE_FORMAT_NOT_VALID);
            }
            if (mobile.indexOf("84") == 0 && mobile.length() == 11) return mobile;
            if (mobile.length() == 9) {
                mobile = "84" + mobile;
            } else if (mobile.length() == 10 && mobile.indexOf("0") == 0) {
                mobile = mobile.replaceFirst("0", "84");
            } else {
                throw new NVException(ErrorCode.PHONE_FORMAT_NOT_VALID);
            }
        }
        return mobile;
    }

    public static String deletePrefixImagesOrVideo(String url) {
        if (StringUtils.hasText(url)) {
            return url.replaceFirst(Constant.Prefix.DELETE_PREFIX_SERVICE, "");
        }
        return "";
    }

    public static String generateTTNBCode() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyy"));
        int random = ThreadLocalRandom.current().nextInt(0, 1000000);
        return String.format("TTNB_%s_%06d", datePart, random);
    }

    public static String generateTTKHCode(String orderCode) {
        return "TTKH_" + orderCode + "_" + random2Chars();
    }

    private static String random2Chars() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        char c1 = ALPHA_NUM.charAt(random.nextInt(ALPHA_NUM.length()));
        char c2 = ALPHA_NUM.charAt(random.nextInt(ALPHA_NUM.length()));
        return "" + c1 + c2;
    }

    public static void writeHeader(Worksheet sheet, Integer rowIndex, CellDto cellDto, boolean isAdminMerchant, boolean isStaffInternal) {
        int col = 0;
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle1());
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle2());
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle3());
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle4());
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle5());
        if (!isAdminMerchant && !isStaffInternal) {
            checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitleMerchant());
        }
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle6());
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle7());
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle8());
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle9());
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle10());
        checkBeforeWriteHeaderCell(sheet, rowIndex, col++, cellDto.getTitle10());
        if (!isAdminMerchant) {
            checkBeforeWriteHeaderCell(sheet, rowIndex, col, cellDto.getTitleStaff());
        }
    }

    public static void checkBeforeWriteHeaderCell(Worksheet sheet, Integer rowIndex, int col, String title) {
        if (StringUtils.hasText(title)) {
            writeHeaderCell(sheet, rowIndex, col, title);
        }
    }

    public static void writeHeaderCell(Worksheet sheet, int rowIndex, int col, String title) {
        sheet.style(rowIndex, col)
                .bold()
                .horizontalAlignment("center")
                .verticalAlignment("center")
                .set();
        sheet.value(rowIndex, col, title);
    }

}
