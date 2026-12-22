package io.github.geekingdevil.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.appium.java_client.remote.SupportsContextSwitching;
import io.github.geekingdevil.mobile.util.Waits;
import io.qameta.allure.Step;
import java.time.Duration;
import java.util.Set;
import org.openqa.selenium.WebElement;

/** A WebView that loads webdriver.io; exercises context switching between native and web. */
public class WebViewScreen extends BaseScreen {

    public static final String NATIVE_CONTEXT = "NATIVE_APP";

    @AndroidFindBy(className = "android.webkit.WebView")
    @iOSXCUITFindBy(className = "XCUIElementTypeWebView")
    private WebElement webView;

    public WebViewScreen(AppiumDriver driver) {
        super(driver);
    }

    @Override
    protected WebElement marker() {
        return webView;
    }

    private SupportsContextSwitching contexts() {
        return (SupportsContextSwitching) driver;
    }

    /** Wait until a WEBVIEW_* context exists and switch to it. The name is vendor-specific, the prefix is not. */
    @Step("Switch to the web view context")
    public WebViewScreen switchToWebView() {
        String name = Waits.until(driver, Duration.ofSeconds(30), "a WEBVIEW context", d -> contexts().getContextHandles()
                .stream().filter(c -> c.startsWith("WEBVIEW")).findFirst().orElse(null));
        contexts().context(name);
        return this;
    }

    @Step("Switch back to the native context")
    public WebViewScreen switchToNative() {
        contexts().context(NATIVE_CONTEXT);
        return this;
    }

    public Set<String> contextHandles() {
        return contexts().getContextHandles();
    }

    public String currentContext() {
        return contexts().getContext();
    }

    /** Page title, read inside the web context after it finished loading. */
    public String pageTitle() {
        return Waits.until(driver, Duration.ofSeconds(30), "web page title", d -> {
            String title = d.getTitle();
            return title == null || title.isBlank() ? null : title;
        });
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
