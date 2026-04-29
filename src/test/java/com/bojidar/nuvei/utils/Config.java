package com.bojidar.nuvei.utils;

public class Config {

    public static String getToken() {
        return getEnv("GITHUB_TOKEN");
    }

    public static String getOptionalToken() {
        return getOptionalEnv("GITHUB_TOKEN");
    }

    public static String getLimitedToken() {
        return getOptionalEnv("GITHUB_LIMITED_TOKEN");
    }

    private static String getEnv(String key) {
        String value = System.getenv(key);

        if (value == null || value.isBlank()) {
            throw new RuntimeException(key + " is not set");
        }

        return value;
    }

    private static String getOptionalEnv(String key) {
        String value = System.getenv(key);

        if (value == null || value.isBlank()) {
            return null;
        }

        return value;
    }
}
