package com.eactive.eai.rms.ext.kakaocard.watchtower;

public interface WatchTowerService {

    /**
     * Send message to warn channel of watch tower.
     * <p>
     * provide message format like slf4j
     * </p>
     * <p>
     * ex) wann("hi {}, hello {}", new Person(), ner Person())
     * </p>
     *
     * @param format formatted message
     * @param args
     */
    void warn(WatchTowerCommonParams prop, String format, Object... args);

    /**
     * Send message to crit channel of watch tower.
     * <p>
     * provide message format like slf4j
     * </p>
     * <p>
     * ex) crit("hi {}, hello {}", new Person(), ner Person())
     * </p>
     *
     * @param format formatted message
     * @param args
     */
    void crit(WatchTowerCommonParams prop, String format, Object... args);
}
