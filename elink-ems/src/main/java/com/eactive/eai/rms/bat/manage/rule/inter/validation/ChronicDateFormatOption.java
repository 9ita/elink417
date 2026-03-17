package com.eactive.eai.rms.bat.manage.rule.inter.validation;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.time.format.DateTimeFormatter;

@Getter
public class ChronicDateFormatOption {

    public static final String TILDE = "~";
    public static final String MINUS = "-";
    public static final String PLUS = "+";
    public static final String NONE = "";

    private DateTimeFormatter formatter;
    private String chronicOption;
    private String direction;
    private int amount;
    private int regexGroupIndex;

    public void setFormatter(DateTimeFormatter formatter) {
        this.formatter = formatter;
    }

    public void setChronicOption(String chronicOption) {
        if (StringUtils.isBlank(chronicOption)) {
            this.chronicOption = "";
        } else if ("D".equalsIgnoreCase(chronicOption)) {
            this.chronicOption = "DAYS";
        } else if ("H".equalsIgnoreCase(chronicOption)) {
            this.chronicOption = "HOURS";
        } else if ("M".equalsIgnoreCase(chronicOption)) {
            this.chronicOption = "MONTHS";
        } else {
            throw new IllegalStateException("Unexpected value: " + chronicOption);
        }
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void setRegexGroupIndex(int regexGroupIndex) {
        this.regexGroupIndex = regexGroupIndex;
    }

}

