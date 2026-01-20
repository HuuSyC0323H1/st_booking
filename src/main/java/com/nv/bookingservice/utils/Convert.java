package com.nv.bookingservice.utils;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Convert {

    // Match ObjectId("xxx") hoặc $oid hoặc string thuần 24 hex
    private static final Pattern OID_PATTERN = Pattern.compile(
            "(?:ObjectId\\(\"([a-fA-F0-9]{24})\"\\))" +    // ObjectId("...")
                    "|(?:\"\\$oid\"\\s*:\\s*\"([a-fA-F0-9]{24})\")" + // "$oid":"..."
                    "|\\b([a-fA-F0-9]{24})\\b"                       // string thuần
    );

    /**
     * Bóc tất cả ObjectId có thể có trong input (JSON / object / string)
     */
    public static List<String> extractAnyOid(Object input) {
        if (input == null) {
            return Collections.emptyList();
        }

        String raw = String.valueOf(input);
        if (raw.isBlank()) {
            return Collections.emptyList();
        }

        List<String> ids = new ArrayList<>();
        Matcher matcher = OID_PATTERN.matcher(raw);

        while (matcher.find()) {
            for (int i = 1; i <= matcher.groupCount(); i++) {
                String value = matcher.group(i);
                if (value != null && !value.isBlank()) {
                    ids.add(value);
                }
            }
        }

        return ids;
    }
}
