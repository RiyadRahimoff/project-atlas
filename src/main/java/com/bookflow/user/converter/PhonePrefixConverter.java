package com.bookflow.user.converter;

import com.bookflow.user.enums.PhonePrefix;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PhonePrefixConverter
        implements AttributeConverter<PhonePrefix, String> {

    @Override
    public String convertToDatabaseColumn(PhonePrefix prefix) {
        return prefix == null ? null : prefix.getValue();
    }

    @Override
    public PhonePrefix convertToEntityAttribute(String value) {
        return value == null ? null : PhonePrefix.fromValue(value);
    }
}