package com.eactive.eai.rms.bat.manage.rule.inter.validation.filename;

import com.eactive.eai.rms.bat.manage.rule.inter.validation.ChronicDateFormatOption;
import org.apache.commons.lang3.StringUtils;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FilenameMatchRuleFactory {

    private static final String DEFAULT_OPTION = "EXACT";

    private static final Pattern bracketPattern = Pattern.compile("(\\{(.*?)([+~-]\\d+D)?\\})");
    private static final Pattern optionValidation = Pattern.compile(".*([+~-]\\d+\\w+)$");
    private static final Pattern optionPattern = Pattern.compile("([+~-])(\\d+)(D)");

    public static FilenameMatchRule create(String patternTemplate, String matchOption) {

        if (StringUtils.isBlank(patternTemplate)) {
            throw new RuntimeException("Regex is null.");
        }

        StringBuffer resultRegexBuilder = new StringBuffer();
        List<ChronicDateFormatOption> extensionList = new ArrayList<>();
        int groupIndex = 1;

        Pattern outerPattern = Pattern.compile("\\(([^)]+)\\)|\\{([^}]+)\\}");
        Matcher outerMatcher = outerPattern.matcher(patternTemplate);

        while (outerMatcher.find()) {

            if (outerMatcher.group(1) != null) {
                // Handle normal groups
                outerMatcher.appendReplacement(resultRegexBuilder, "(" + outerMatcher.group(1) + ")");
                groupIndex++;

            } else if (outerMatcher.group(2) != null) {

                Matcher innerMatcher = bracketPattern.matcher("{" + outerMatcher.group(2) + "}");

                if (innerMatcher.find()) {
                    String content = innerMatcher.group(1);
                    String dateTimeFormat = innerMatcher.group(2);
                    String option = innerMatcher.group(3);

                    try {
                        Pattern.compile(content);
                        outerMatcher.appendReplacement(resultRegexBuilder, content);
                    } catch (Exception e) {
                        ChronicDateFormatOption vo = new ChronicDateFormatOption();

                        try {
                            DateTimeFormatter dateTimeFormatter = new DateTimeFormatterBuilder()
                                    .parseStrict()
                                    .appendPattern(dateTimeFormat.replaceAll("y", "u"))
                                    .toFormatter()
                                    .withResolverStyle(ResolverStyle.STRICT);
                            vo.setFormatter(dateTimeFormatter);
                        } catch (Exception dte) {
                            throw new RuntimeException("Invalid DateTimeFormat: " + dte.getMessage());
                        }

                        Matcher optionValidationMatcher = optionValidation.matcher(dateTimeFormat);
                        if (optionValidationMatcher.find() && option == null) {
                            throw new RuntimeException("Invalid Option: " + optionValidationMatcher.group(1));
                        }

                        if (option != null) {
                            Matcher optionMatcher = optionPattern.matcher(option);
                            if (optionMatcher.find()) {
                                vo.setDirection(optionMatcher.group(1));
                                vo.setAmount(Integer.parseInt(optionMatcher.group(2)));
                                vo.setChronicOption(optionMatcher.group(3));
                            } else {
                                throw new RuntimeException("Invalid Option: " + option);
                            }
                        } else {
                            vo.setDirection("");
                            vo.setChronicOption("");
                            vo.setAmount(0);
                        }

                        vo.setRegexGroupIndex(groupIndex);
                        extensionList.add(vo);

                        // 치환할 문자열 생성
                        String replacement = "(\\.{1," + dateTimeFormat.length() + "})";
                        outerMatcher.appendReplacement(resultRegexBuilder, replacement);
                        groupIndex++;
                    }
                }
            }
        }
        outerMatcher.appendTail(resultRegexBuilder);

        Pattern pattern = Pattern.compile(resultRegexBuilder.toString());

        if (matchOption.equals("EXACT")) {
            return new DateExactMatchRule(pattern, extensionList);
        } else if (matchOption.equals("INCLUDE")) {
            return new DateIncludeMatchRule(pattern, extensionList);
        } else {
            throw new IllegalArgumentException(matchOption);
        }
    }

    public static FilenameMatchRule create(String patternTemplate) {
        return create(patternTemplate, DEFAULT_OPTION);
    }

}
