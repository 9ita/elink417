package com.eactive.eai.util;

import java.util.Properties;

import org.springframework.lang.Nullable;

public class PropertiesUtil {
	public static final String DEFAULT_PAIR_DELIMITER = "=";
	public static final String DEFAULT_ENTRY_DELIMITER = ",";
	
    /**
     * Copies a property from source to destination if the key exists in source.
     *
     * @param source      The source properties.
     * @param destination The destination properties.
     * @param key         The key to check and copy.
     */
    public static void copyPropertyIfPresent(Properties source, Properties destination, Object key) {
        Object value = source.get(key);
        if (value != null) {
            destination.put(key, value);
        }
    }
    
	public static Properties tokenizeToProp(@Nullable String input) {
		return tokenizeToProp(input, DEFAULT_PAIR_DELIMITER, DEFAULT_ENTRY_DELIMITER);
	}

	public static Properties tokenizeToProp(@Nullable String input, String pairDelimiter, String entryDelimiter) {
		Properties prop = new Properties();
		if (input == null || input.isEmpty()) {
			return prop;
		}

		if (pairDelimiter == null || pairDelimiter.isEmpty()) {
			pairDelimiter = DEFAULT_PAIR_DELIMITER;
		}

		if (entryDelimiter == null || entryDelimiter.isEmpty()) {
			entryDelimiter = DEFAULT_ENTRY_DELIMITER;
		}

		String[] pairArr = org.springframework.util.StringUtils.tokenizeToStringArray(input, entryDelimiter);
		for (String pair : pairArr) {
			int separatorIndex = pair.indexOf(pairDelimiter);
			if (separatorIndex != -1) {
				String key = pair.substring(0, separatorIndex).trim();
				String value = pair.substring(separatorIndex + pairDelimiter.length()).trim();
				if (!key.isEmpty()) {
					prop.setProperty(key, value);
				}
			}
		}

		return prop;
	}
}
