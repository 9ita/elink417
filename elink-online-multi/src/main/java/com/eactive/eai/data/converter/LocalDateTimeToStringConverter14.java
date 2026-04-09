package com.eactive.eai.data.converter;

import java.time.LocalDateTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
@Converter(autoApply = false)
public class LocalDateTimeToStringConverter14 implements AttributeConverter<LocalDateTime, String> {

	@Override
	public String convertToDatabaseColumn(LocalDateTime localDateTime) {
		if (localDateTime == null) {
			return null;
		}
		return localDateTime.format(LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSS_14);
	}

	@Override
	public LocalDateTime convertToEntityAttribute(String string) {
		if (StringUtils.isBlank(string)) {
			return null;
		}

		string = string.trim();

		if (string.length() < 14) {
			return LocalDateTime.parse(
				StringUtils.rightPad(string, 14, "0"),
				LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSS_14
			);
		}
		if (string.length() > 14) {
			return LocalDateTime.parse(
				string.substring(0, 14),
				LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSS_14
			);
		}
		return LocalDateTime.parse(string, LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSS_14);
	}
}
