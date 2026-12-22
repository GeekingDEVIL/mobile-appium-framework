package io.github.geekingdevil.mobile.config;

import java.util.Locale;

/** Where the Appium session is created. */
public enum Target {
    /** An Appium server on this machine (started by the framework or already running). */
    LOCAL,
    /** BrowserStack App Automate. */
    BROWSERSTACK,
    /** Sauce Labs Real Device Cloud / emulators. */
    SAUCELABS;

    public static Target from(String value) {
        if (value == null || value.isBlank()) {
            return LOCAL;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "local" -> LOCAL;
            case "browserstack", "bs" -> BROWSERSTACK;
            case "saucelabs", "sauce" -> SAUCELABS;
            default -> throw new IllegalArgumentException("Unknown target '" + value + "' (local|browserstack|saucelabs)");
        };
    }
}
