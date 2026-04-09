package com.eactive.eai.common.stats.vo;

/**
 * 인터페이스 패턴 코드 Enumerator
 * 동기-S, 비동기-A
 * 2025-12-01 sim
 */
public enum InterfacePattern {
    SS,
    SA,
    AS,
    AA,
    UNKNOWN;

    public boolean isBothAsync() {
        return this == AA;
    }

    public static InterfacePattern from(String code) {
        if (code == null || code.trim().length() != 2) {
            return UNKNOWN;
        }
        try {
            return InterfacePattern.valueOf(code.trim().toUpperCase());
        } catch (Exception e) {
            return UNKNOWN;
        }
    }
}
