package com.eactive.eai.rms.bat.manage.rule.inter.validation.filename;


import com.eactive.eai.rms.bat.manage.rule.inter.validation.ChronicDateFormatOption;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 특수식으로 변환한 날짜까지의 범위를 Match 로 판단함. <br>
 * ex) <br>
 * Filename1: TST_식별한글테스트2024년09월10일_abc.tmp <br>
 * Filename2: TST_식별한글테스트2024년09월11일_abc.tmp <br>
 * Filename3: TST_식별한글테스트2024년09월12일_abc.tmp <br>
 * Pattern: ^TST_식별한글테스트{yyyy년MM월dd일-2D}_(.*)?\.tmp$ <br>
 * Today: 2024-09-12 <br>
 * => Filename1, Filename2, Filename3 Match. <br>
 * <br>
 * ChronicDateFormatOption.TILDE (~) 사용 가능 <br>
 * ex) <br>
 * Filename1: TST_식별한글테스트2024년09월11일_abc.tmp <br>
 * Filename2: TST_식별한글테스트2024년09월12일_abc.tmp <br>
 * Filename3: TST_식별한글테스트2024년09월13일_abc.tmp <br>
 * Pattern: ^TST_식별한글테스트{yyyy년MM월dd일~1D}_(.*)?\.tmp$ <br>
 * Today: 2024-09-12 <br>
 * => Filename1, Filename2, Filename3 Match. <br>
 */
public class DateIncludeMatchRule extends FilenameMatchRule {

    protected DateIncludeMatchRule(Pattern pattern, List<ChronicDateFormatOption> dateFormatOptionList) {
        super(pattern, dateFormatOptionList);
    }

    @Override
    public boolean isFileNameMatch(String fileName) {
        final LocalDateTime now = LocalDateTime.now();

        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {

            for (ChronicDateFormatOption option : dateFormatOptionList) {

                String dateTimeString = matcher.group(option.getRegexGroupIndex());

                LocalDateTime extractedFromFileName = anyTemporalToLocalDateTime(dateTimeString, option.getFormatter());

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
                        if (!(eqAfter(extractedFromFileName, now) && eqBefore(extractedFromFileName, plus))) {
                            return false;
                        }
                        break;
                    case ChronicDateFormatOption.MINUS:
                        if (!(eqAfter(extractedFromFileName, minus) && eqBefore(extractedFromFileName, now))) {
                            return false;
                        }
                        break;
                    case ChronicDateFormatOption.TILDE:
                        if (!(eqAfter(extractedFromFileName, minus) && eqBefore(extractedFromFileName, plus))) {
                            return false;
                        }
                        break;
                    default:
                        throw new RuntimeException("Invalid Option: " + option.getDirection());
                }
            }

            return true;
        } else {
            throw new RuntimeException("FileName not matched the pattern. FileName: " + fileName + "Pattern: " + pattern);
        }
    }

    private boolean eqAfter(LocalDateTime base, LocalDateTime comparison) {
        return base.isAfter(comparison) || base.equals(comparison);
    }

    private boolean eqBefore(LocalDateTime base, LocalDateTime comparison) {
        return base.isBefore(comparison) || base.equals(comparison);
    }

}
