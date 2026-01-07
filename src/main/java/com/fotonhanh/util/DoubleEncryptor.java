package com.fotonhanh.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.util.StringUtils;

@Converter
public class DoubleEncryptor implements AttributeConverter<Double, String> {

    @Override
    public String convertToDatabaseColumn(Double attribute) {
        if (attribute == null) {
            return null;
        }
        return EncryptionUtil.encrypt(String.valueOf(attribute));
    }

    @Override
    public Double convertToEntityAttribute(String dbData) {
        if (!StringUtils.hasText(dbData)) {
            return null;
        }
        try {
            return Double.parseDouble(EncryptionUtil.decrypt(dbData));
        } catch (Exception e) {
            try {
                return Double.parseDouble(dbData);
            } catch (NumberFormatException ex) {
                return 0.0;
            }
        }
    }
}