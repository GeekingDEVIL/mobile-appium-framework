package io.github.geekingdevil.mobile.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.geekingdevil.mobile.screens.WebViewScreen;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic("Native demo app")
@Feature("Hybrid: web view")
public class WebViewTests extends BaseTest {

    @Test(groups = {"regression", "webview"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Switch into the web view and back to native")
    public void switchesBetweenNativeAndWebContexts() {
        WebViewScreen web = tabBar.openWebView().waitUntilDisplayed(WebViewScreen.class).switchToWebView();
        assertThat(web.currentContext()).startsWith("WEBVIEW");
        assertThat(web.pageTitle()).containsIgnoringCase("webdriver");
        assertThat(web.currentUrl()).contains("webdriver.io");
        web.switchToNative();
        assertThat(web.currentContext()).isEqualTo(WebViewScreen.NATIVE_CONTEXT);
        assertThat(tabBar.isDisplayed()).as("native tab bar reachable again").isTrue();
    }
}
