package io.github.geekingdevil.mobile.listeners;

import io.appium.java_client.AppiumDriver;
import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.driver.DriverManager;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.logging.LogEntry;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** On failure: screenshot, page source and the device log tail go to Allure. */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);
    private static final int LOG_TAIL_LINES = 300;

    @Override
    public void onTestStart(ITestResult result) {
        Config config = Config.get();
        Allure.parameter("platform", config.value("platform", "n/a"));
        Allure.parameter("profile", config.value("profile", "n/a"));
        Allure.parameter("target", config.target().name().toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (!DriverManager.hasDriver()) {
            return;
        }
        AppiumDriver driver = DriverManager.driver();
        try {
            Allure.addAttachment("screenshot", "image/png",
                    new ByteArrayInputStream(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES)), ".png");
        } catch (RuntimeException e) {
            LOG.warn("Screenshot failed: {}", e.getMessage());
        }
        try {
            pageSource(driver.getPageSource());
        } catch (RuntimeException e) {
            LOG.warn("Page source failed: {}", e.getMessage());
        }
        try {
            deviceLog(deviceLogTail(driver));
        } catch (RuntimeException e) {
            LOG.warn("Device log failed: {}", e.getMessage());
        }
    }

    @Attachment(value = "page source", type = "application/xml", fileExtension = ".xml")
    static String pageSource(String source) {
        return source;
    }

    @Attachment(value = "device log (tail)", type = "text/plain", fileExtension = ".log")
    static String deviceLog(String log) {
        return log;
    }

    static String deviceLogTail(AppiumDriver driver) {
        String type = DriverManager.platformOf(driver) == Platform.ANDROID ? "logcat" : "syslog";
        List<LogEntry> entries = driver.manage().logs().get(type).getAll();
        int from = Math.max(0, entries.size() - LOG_TAIL_LINES);
        return entries.subList(from, entries.size()).stream().map(LogEntry::getMessage).collect(Collectors.joining("\n"));
    }
}
