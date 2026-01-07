package com.fotonhanh.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

@Component
public class NumberToVietnamese {

    private static final String[] NUMBER_TEXT = {
            "không", "một", "hai", "ba", "bốn", "năm",
            "sáu", "bảy", "tám", "chín"
    };

    private static final String[] UNIT_TEXT = {
            "", "nghìn", "triệu", "tỷ"
    };

    public static String readMoney(Long amount) {
        if (amount == null) {
            return "";
        }

        long number = amount;
        if (number == 0) {
            return "không";
        }

        List<String> groups = new ArrayList<>();
        int unitIndex = 0;

        while (number > 0) {
            int group = (int) (number % 1000);
            if (group != 0) {
                String groupText = readGroup(group);
                if (!groupText.isEmpty()) {
                    if (unitIndex > 0) {
                        groupText = groupText + " " + UNIT_TEXT[unitIndex];
                    }
                    groups.add(0, groupText);
                }
            }
            number /= 1000;
            unitIndex++;
        }

        // Xử lý nối chuỗi và chuẩn hóa khoảng trắng
        return String.join(" ", groups)
                .replaceAll("\\s+", " ")
                .trim();
    }

    // Đọc 3 chữ số
    private static String readGroup(int number) {
        int hundreds = number / 100;
        int tensUnits = number % 100;
        int tens = tensUnits / 10;
        int units = tensUnits % 10;

        StringBuilder sb = new StringBuilder();

        // Hàng trăm
        if (hundreds > 0) {
            sb.append(NUMBER_TEXT[hundreds]).append(" trăm");
        }

        // Hàng chục
        if (tens > 1) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(NUMBER_TEXT[tens]).append(" mươi");
        } else if (tens == 1) {
            if (sb.length() > 0) sb.append(" ");
            sb.append("mười");
        } else if (tens == 0 && hundreds > 0 && units > 0) {
            if (sb.length() > 0) sb.append(" ");
            sb.append("lẻ");
        }

        // Hàng đơn vị
        if (units > 0) {
            if (sb.length() > 0) sb.append(" ");
            if (tens > 1 && units == 1) {
                sb.append("mốt");
            } else if (tens >= 1 && units == 5) {
                sb.append("lăm");
            } else {
                sb.append(NUMBER_TEXT[units]);
            }
        }

        return sb.toString().trim();
    }

    // Test nhanh
//    public static void main(String[] args) {
//        System.out.println(readMoney(new BigDecimal("10000000")));    // mười triệu
//        System.out.println(readMoney(new BigDecimal("10567798")));   // mười triệu năm trăm sáu mươi bảy nghìn bảy trăm chín mươi tám
//        System.out.println(readMoney(new BigDecimal("1005")));       // một nghìn không trăm lẻ năm
//        System.out.println(readMoney(new BigDecimal("1015")));       // một nghìn không trăm mười lăm
//        System.out.println(readMoney(new BigDecimal("1000000001"))); // một tỷ không trăm lẻ một
//    }
}
