package io.github.geekingdevil.mobile.config;

import java.util.Locale;

/** The two mobile platforms the framework drives. Everything platform-specific keys off this enum. */
public enum Platform {
    ANDROID("Android", "UiAutomator2"),
    IOS("iOS", "XCUITest");

    private final String platformName;
    private final String automationName;

    Platform(String platformName, String automationName) {
        this.platformName = platformName;
        this.automationName = automationName;
    }

    public String platformName() {
        return platformName;
    }

    public String automationName() {
        return automationName;
    }

    public static Platform from(String value) {
        if (value == null) {
            throw new IllegalArgumentException("platform is required (android|ios)");
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "android" -> ANDROID;
            case "ios" -> IOS;
            default -> throw new IllegalArgumentException("Unknown platform '" + value + "' (expected android|ios)");
        };
    }
}
