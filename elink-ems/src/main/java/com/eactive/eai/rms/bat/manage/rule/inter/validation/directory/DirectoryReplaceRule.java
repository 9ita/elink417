package com.eactive.eai.rms.bat.manage.rule.inter.validation.directory;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.rms.bat.manage.rule.inter.validation.ChronicDateFormatOption;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ex)
 * /directory/sample/{yyyyMMdd-1D}/temp/{MMdd-1D}/
 * => /directory/sample/20240911/temp/20240911/
 */
public class DirectoryReplaceRule {

    private static final Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    private static final Pattern bracketPattern = Pattern.compile("\\{(.*?)([+~-]\\d+D)?\\}");
    private static final Pattern optionValidation = Pattern.compile(".*([+~-]\\d+\\w+)$");
    private static final Pattern optionPattern = Pattern.compile("([+~-])(\\d+)(D)");

    public static String replace(String directory) {

        logger.debug("Directory replace start. original[" + directory + "]");

        Matcher matcher = bracketPattern.matcher(directory);

        LocalDate now = LocalDate.now();

        StringBuffer resultPath = new StringBuffer();

        int groupIndex = 1;

        while (matcher.find()) {

            /* DateTimeFormat, Option 추출 */
            String dateTimeFormat = matcher.group(1);
            String option = matcher.group(2);

            /* ChronicDateFormatOption 추출 */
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
            /* ChronicDateFormatOption End */

            /* 옵션별 처리 하여 Directory Replace */
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateTimeFormat);

            if (vo.getDirection().equals(ChronicDateFormatOption.PLUS)) {
                LocalDate plus = now.plus(vo.getAmount(), ChronoUnit.valueOf(vo.getChronicOption()));
                String formattedDate = plus.format(formatter);
                matcher.appendReplacement(resultPath, formattedDate);
            } else if (vo.getDirection().equals(ChronicDateFormatOption.MINUS)) {
                LocalDate minus = now.minus(vo.getAmount(), ChronoUnit.valueOf(vo.getChronicOption()));
                String formattedDate = minus.format(formatter);
                matcher.appendReplacement(resultPath, formattedDate);
            } else {
                String formattedDate = now.format(formatter);
                matcher.appendReplacement(resultPath, formattedDate);
            }

        }
        matcher.appendTail(resultPath);

        logger.debug("Directory replace end. replaced[" + resultPath.toString() + "]");

        return resultPath.toString();
    }

}