package io.github.geekingdevil.mobile.util;

import io.github.geekingdevil.mobile.config.Platform;
import org.openqa.selenium.By;

/**
 * Locators that cannot be expressed with a single accessibility id and therefore differ per platform.
 * Everything else uses {@code @AndroidFindBy(accessibility=...)} + {@code @iOSXCUITFindBy(accessibility=...)}
 * on the screen classes; keep this file small.
 */
public final class Locators {

    private Locators() {
    }

    /** An element whose visible text is exactly {@code text}. */
    public static By text(Platform platform, String text) {
        String literal = xpathLiteral(text);
        return switch (platform) {
            case ANDROID -> By.xpath("//*[@text=" + literal + "]");
            case IOS -> By.xpath("//*[@name=" + literal + " or @label=" + literal + " or @value=" + literal + "]");
        };
    }

    /** An element whose visible text contains {@code fragment}. */
    public static By textContains(Platform platform, String fragment) {
        String literal = xpathLiteral(fragment);
        return switch (platform) {
            case ANDROID -> By.xpath("//*[contains(@text, " + literal + ")]");
            case IOS -> By.xpath("//*[contains(@name, " + literal + ") or contains(@label, " + literal + ")]");
        };
    }

    /**
     * React Native {@code testID}: on Android it surfaces as {@code resource-id} without a package prefix, which
     * UiAutomator2's {@code id} strategy would wrongly prefix, so match the attribute directly. On iOS it is the
     * accessibility identifier.
     */
    public static By testId(Platform platform, String testId) {
        return switch (platform) {
            case ANDROID -> By.xpath("//*[@resource-id=" + xpathLiteral(testId) + "]");
            case IOS -> By.id(testId);
        };
    }

    /** Quote a string for XPath 1.0, which has no escape character. */
    public static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        StringBuilder sb = new StringBuilder("concat(");
        String[] parts = value.split("'", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append(", \"'\", ");
            }
            sb.append('\'').append(parts[i]).append('\'');
        }
        return sb.append(')').toString();
    }
}
