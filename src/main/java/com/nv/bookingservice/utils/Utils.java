package com.nv.bookingservice.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.nv.bookingservice.infrastructure.constants.ErrorCode;
import com.nv.bookingservice.infrastructure.exception.NVException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;

/**
 * @author dupd
 */
public class Utils {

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

}
