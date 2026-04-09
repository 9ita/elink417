package com.eactive.eai.data.converter;

import java.time.LocalDateTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
@Converter(autoApply = false)
public class LocalDateTimeToStringConverter17 implements AttributeConverter<LocalDateTime, String> {

	@Override
	public String convertToDatabaseColumn(LocalDateTime localDateTime) {
		if (localDateTime == null) {
			return null;
		}
		return localDateTime.format(LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSSSSS_17);
	}

	@Override
	public LocalDateTime convertToEntityAttribute(String string) {
		if (StringUtils.isBlank(string)) {
			return null;
		}

		string = string.trim();

		if (string.length() < 17) {
			return LocalDateTime.parse(
				StringUtils.rightPad(string, 17, "0"),
				LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSSSSS_17
			);
		}
		if (string.length() > 17) {
			return LocalDateTime.parse(
				string.substring(0, 17),
				LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSSSSS_17
			);
		}
		return LocalDateTime.parse(string, LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSSSSS_17);
	}
}
