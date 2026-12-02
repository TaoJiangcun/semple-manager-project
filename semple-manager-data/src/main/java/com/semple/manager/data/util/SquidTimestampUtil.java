package com.semple.manager.data.util;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class SquidTimestampUtil {


    public static String parseSquidTimestamp(String ts) {
        if (ts == null || ts.isEmpty()) {
            throw new IllegalArgumentException("Timestamp cannot be null or empty");
        }

        String[] parts = ts.split("\\.", 2);
        long seconds = Long.parseLong(parts[0]);
        int millis = 0;

        if (parts.length == 2 && !parts[1].isEmpty()) {
            String frac = parts[1];
            // 补齐到 3 位毫秒
            if (frac.length() > 3) {
                frac = frac.substring(0, 3);
            } else {
                while (frac.length() < 3) {
                    frac += "0";
                }
            }
            millis = Integer.parseInt(frac);
        }
        return   DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss:SSS").format(Instant.ofEpochMilli(seconds * 1000L + millis).atZone(ZoneId.of("Asia/Shanghai")));
    }
}
