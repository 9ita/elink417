package com.eactive.eai.rms.bat.manage.rule.inter.validation.filename;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.rms.bat.manage.rule.inter.validation.ChronicDateFormatOption;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;

import static java.time.temporal.ChronoField.*;

@Getter
public abstract class FilenameMatchRule {

    protected final Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    protected final Pattern pattern;

    protected final List<ChronicDateFormatOption> dateFormatOptionList;

    protected FilenameMatchRule(Pattern pattern, List<ChronicDateFormatOption> dateFormatOptionList) {
        this.pattern = pattern;
        this.dateFormatOptionList = dateFormatOptionList;
    }

    public abstract boolean isFileNameMatch(String fileName);

    protected static LocalDateTime anyTemporalToLocalDateTime(String dateTimeString, DateTimeFormatter formatter) {
        if (containsHOUR(formatter) || containsMINUTE(formatter) || containsSECOND(formatter)) {
            if (containsYEAR(formatter) || containsMONTH(formatter) || containsDAY(formatter)) {
                return LocalDateTime.parse(dateTimeString, formatter);
            } else {
                return LocalTime.parse(dateTimeString, formatter).atDate(LocalDate.now());
            }
        } else if (containsYEAR(formatter) && containsMONTH(formatter) && !containsDAY(formatter)) {
            return YearMonth.parse(dateTimeString, formatter).atDay(1).atStartOfDay();
        } else if (containsMONTH(formatter) && containsDAY(formatter) && !containsYEAR(formatter)) {
            return MonthDay.parse(dateTimeString, formatter).atYear(LocalDateTime.now().getYear()).atStartOfDay();
        } else {
            return LocalDate.parse(dateTimeString, formatter).atStartOfDay();
        }
    }

    protected static boolean containsYEAR(DateTimeFormatter formatter) {
        return StringUtils.containsAny(formatter.toString(), YEAR.toString(), YEAR_OF_ERA.toString());
    }

    protected static boolean containsMONTH(DateTimeFormatter formatter) {
        return StringUtils.contains(formatter.toString(), MONTH_OF_YEAR.toString());
    }

    protected static boolean containsDAY(DateTimeFormatter formatter) {
        return StringUtils.containsAny(formatter.toString(), DAY_OF_YEAR.toString(), DAY_OF_WEEK.toString(), DAY_OF_MONTH.toString());
    }

    protected static boolean containsHOUR(DateTimeFormatter formatter) {
        return StringUtils.containsAny(formatter.toString(), HOUR_OF_DAY.toString(), HOUR_OF_AMPM.toString());
    }

    protected static boolean containsMINUTE(DateTimeFormatter formatter) {
        return StringUtils.containsAny(formatter.toString(), MINUTE_OF_HOUR.toString(), MINUTE_OF_DAY.toString());
    }

    protected static boolean containsSECOND(DateTimeFormatter formatter) {
        return StringUtils.containsAny(formatter.toString(), SECOND_OF_DAY.toString(), SECOND_OF_MINUTE.toString());
    }

}
