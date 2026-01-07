package com.fotonhanh.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class CodeByTimeGenerator {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyMMddHHmmss"); // 12 ký tự
    private static final Random RANDOM = new Random();

    /**
     * Sinh mã orderCode duy nhất theo thời gian thực (15 chữ số, an toàn cho JS/DB)
     * @return mã order dạng long, ví dụ: 251013232454134L
     */
    public static long generateOrderCode() {
        // 12 ký tự thời gian, ví dụ: 251013232454 (yyMMddHHmmss)
        String timestamp = LocalDateTime.now().format(FORMATTER);
        int random = RANDOM.nextInt(900) + 100; // thêm 3 số random 100–999
        String codeStr = timestamp + random;   // tổng = 15 ký tự → an toàn

        return Long.parseLong(codeStr);
    }
}
