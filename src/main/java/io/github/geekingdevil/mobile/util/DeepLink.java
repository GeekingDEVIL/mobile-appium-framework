package io.github.geekingdevil.mobile.util;

import io.appium.java_client.AppiumDriver;
import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.driver.DriverManager;
import io.qameta.allure.Step;
import java.util.Map;

/** Opens a deep link in the app under test with the vendor-neutral {@code mobile: deepLink} command. */
public final class DeepLink {

    private DeepLink() {
    }

    @Step("Open deep link {url}")
    public static void open(AppiumDriver driver, String url, String appId) {
        Platform platform = DriverManager.platformOf(driver);
        String idKey = platform == Platform.ANDROID ? "package" : "bundleId";
        driver.executeScript("mobile: deepLink", Map.of("url", url, idKey, appId));
    }
}
