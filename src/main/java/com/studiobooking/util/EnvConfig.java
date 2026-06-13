package com.studiobooking.util;

import io.github.cdimascio.dotenv.Dotenv;

public class EnvConfig {
    private static final Dotenv dotenv = Dotenv.configure()
            .directory("./")
            .ignoreIfMalformed()
            .ignoreIfMissing()
            .load();

    public static String get(String key, String defaultValue) {
        return dotenv.get(key, defaultValue);
    }

    public static String get(String key) {
        return dotenv.get(key, "");
    }
}
