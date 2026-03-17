package com.eactive.eai.rms.bat.manage.rule.inter.validation.filename;



import com.eactive.eai.rms.bat.manage.rule.inter.validation.ChronicDateFormatOption;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 특수식으로 변환한 정확한 날짜만 Match 로 판단함. <br>
 * ex) <br>
 * Filename1: TST_식별한글테스트2024년09월10일_abc.tmp <br>
 * Filename2: TST_식별한글테스트2024년09월11일_abc.tmp <br>
 * Filename3: TST_식별한글테스트2024년09월12일_abc.tmp <br>
 * Pattern: ^TST_식별한글테스트{yyyy년MM월dd일-2D}_(.*)?\.tmp$ <br>
 * Today: 2024-09-12 <br>
 * <br>
 * Filename1 Match, Filename2, Filename3 NOT Match.
 */
public class DateExactMatchRule extends FilenameMatchRule {

    protected DateExactMatchRule(Pattern pattern, List<ChronicDateFormatOption> dateFormatOptionList) {
        super(pattern, dateFormatOptionList);
    }

    @Override
    public boolean isFileNameMatch(String fileName) {

        final LocalDateTime now = LocalDateTime.now();

        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {

            for (ChronicDateFormatOption option : dateFormatOptionList) {

                String dateTimeString = matcher.group(option.getRegexGroupIndex());

                if (option.getDirection().equals(ChronicDateFormatOption.NONE)) {
                    if (dateTimeString.equals(now.format(option.getFormatter()))) {
                        continue;
                    } else {
                        return false;
                    }
                }

                LocalDateTime plus = now.plus(option.getAmount(), ChronoUnit.valueOf(option.getChronicOption()));
                LocalDateTime minus = now.minus(option.getAmount(), ChronoUnit.valueOf(option.getChronicOption()));

                switch (option.getDirection()) {
                    case ChronicDateFormatOption.PLUS:
                        if (!dateTimeString.equals(plus.format(option.getFormatter()))) {
                            return false;
                        }
                        break;
                    case ChronicDateFormatOption.MINUS:
                        if (!dateTimeString.equals(minus.format(option.getFormatter()))) {
                            return false;
                        }
                        break;
                    case ChronicDateFormatOption.TILDE:
                        throw new UnsupportedOperationException("tilde(~) option is not supported in ExactTimeMatchOption.");
                    default:
                        throw new RuntimeException("Invalid Option: " + option.getDirection());
                }
            }

            return true;
        } else {
            logger.debug("FileName not matched the pattern. FileName[" + fileName + "] Pattern[" + pattern + "]");
            return false;
        }
    }

}
