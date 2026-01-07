package com.fotonhanh.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.codec.digest.HmacUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class SignatureUtils {
    public static String signForPayout(String jsonBody, String checksumKey) throws Exception {
        // Parse JSON body thành Map
        Map<String, Object> map = new ObjectMapper().readValue(jsonBody, Map.class);

        // Deep sort object
        Map<String, Object> sorted = deepSort(map);

        // Convert thành query string
        StringBuilder sb = new StringBuilder();
        for (Iterator<String> it = sorted.keySet().iterator(); it.hasNext();) {
            String key = it.next();
            Object value = sorted.get(key);

            String strValue = (value == null) ? "" : value.toString();
            sb.append(URLEncoder.encode(key, StandardCharsets.UTF_8));
            sb.append("=");
            sb.append(URLEncoder.encode(strValue, StandardCharsets.UTF_8));
            if (it.hasNext()) sb.append("&");
        }

        // HMAC-SHA256
        return new HmacUtils("HmacSHA256", checksumKey).hmacHex(sb.toString());
    }

    private static Map<String, Object> deepSort(Map<String, Object> map) {
        Map<String, Object> sorted = new TreeMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getValue() instanceof Map) {
                sorted.put(entry.getKey(), deepSort((Map<String, Object>) entry.getValue()));
            } else if (entry.getValue() instanceof List) {
                // giữ nguyên thứ tự array, nhưng nếu phần tử là object thì sort
                List<Object> arr = new ArrayList<>();
                for (Object item : (List<?>) entry.getValue()) {
                    if (item instanceof Map) {
                        arr.add(deepSort((Map<String, Object>) item));
                    } else {
                        arr.add(item);
                    }
                }
                sorted.put(entry.getKey(), arr);
            } else {
                sorted.put(entry.getKey(), entry.getValue());
            }
        }
        return sorted;
    }
}
