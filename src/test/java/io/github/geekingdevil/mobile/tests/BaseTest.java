package io.github.geekingdevil.mobile.tests;

import io.appium.java_client.AppiumDriver;
import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.driver.AppiumServerManager;
import io.github.geekingdevil.mobile.driver.DriverManager;
import io.github.geekingdevil.mobile.screens.TabBar;
import io.github.geekingdevil.mobile.util.AppLifecycle;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

/**
 * A fresh session per test: slower than one session per class, but every test starts from the same app state and
 * a failure cannot poison the next test. The Appium server (when the framework starts it) lives for the suite.
 */
public abstract class BaseTest {

    public static final String ANDROID_APP_ID = "com.wdiodemoapp";
    public static final String IOS_APP_ID = "org.wdiodemoapp";

    protected AppiumDriver driver;
    protected TabBar tabBar;

    @BeforeMethod(alwaysRun = true)
    public void startSession() {
        driver = DriverManager.start(Config.get());
        tabBar = new TabBar(driver).waitUntilDisplayed(TabBar.class);
    }

    @AfterMethod(alwaysRun = true)
    public void endSession() {
        DriverManager.quit();
    }

    @AfterSuite(alwaysRun = true)
    public void stopAppiumServer() {
        AppiumServerManager.get().stop();
    }

    protected String appId() {
        return DriverManager.platform() == Platform.ANDROID ? ANDROID_APP_ID : IOS_APP_ID;
    }

    protected AppLifecycle app() {
        return new AppLifecycle(driver, appId());
    }
}
