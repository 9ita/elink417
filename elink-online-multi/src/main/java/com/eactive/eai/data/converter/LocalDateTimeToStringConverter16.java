package com.eactive.eai.data.converter;

import java.time.LocalDateTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
@Converter(autoApply = false)
@Deprecated
public class LocalDateTimeToStringConverter16 implements AttributeConverter<LocalDateTime, String> {

	@Override
	public String convertToDatabaseColumn(LocalDateTime localDateTime) {
		String tempTimeStamp = localDateTime.format(LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSSSSS_17);
		tempTimeStamp = tempTimeStamp.substring(0, 16);
		return tempTimeStamp;
	}

	@Override
	public LocalDateTime convertToEntityAttribute(String string) {
		if (StringUtils.isBlank(string)) {
			return null;
		}

		string = string.trim();

		if (string.length() < 16) {
			return LocalDateTime.parse(
				StringUtils.rightPad(string, 16, "0"),
				LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSSSSS_16
			);
		}
		if (string.length() > 16) {
			return LocalDateTime.parse(
				string.substring(0, 16),
				LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSSSSS_16
			);
		}
		return LocalDateTime.parse(string, LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSSSSS_16);
	}
}
