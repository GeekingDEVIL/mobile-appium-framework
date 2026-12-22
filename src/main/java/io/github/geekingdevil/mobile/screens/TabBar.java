package io.github.geekingdevil.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

/** The bottom tab bar, present on every screen. */
public class TabBar extends BaseScreen {

    @AndroidFindBy(accessibility = "Home")
    @iOSXCUITFindBy(accessibility = "Home")
    private WebElement home;

    @AndroidFindBy(accessibility = "Webview")
    @iOSXCUITFindBy(accessibility = "Webview")
    private WebElement webview;

    @AndroidFindBy(accessibility = "Login")
    @iOSXCUITFindBy(accessibility = "Login")
    private WebElement login;

    @AndroidFindBy(accessibility = "Forms")
    @iOSXCUITFindBy(accessibility = "Forms")
    private WebElement forms;

    @AndroidFindBy(accessibility = "Swipe")
    @iOSXCUITFindBy(accessibility = "Swipe")
    private WebElement swipe;

    @AndroidFindBy(accessibility = "Drag")
    @iOSXCUITFindBy(accessibility = "Drag")
    private WebElement drag;

    public TabBar(AppiumDriver driver) {
        super(driver);
    }

    @Override
    protected WebElement marker() {
        return home;
    }

    @Step("Open the Home tab")
    public HomeScreen openHome() {
        tap(home);
        return new HomeScreen(driver).waitUntilDisplayed(HomeScreen.class);
    }

    @Step("Open the Login tab")
    public LoginScreen openLogin() {
        tap(login);
        return new LoginScreen(driver).waitUntilDisplayed(LoginScreen.class);
    }

    @Step("Open the Forms tab")
    public FormsScreen openForms() {
        tap(forms);
        return new FormsScreen(driver).waitUntilDisplayed(FormsScreen.class);
    }

    @Step("Open the Swipe tab")
    public SwipeScreen openSwipe() {
        tap(swipe);
        return new SwipeScreen(driver).waitUntilDisplayed(SwipeScreen.class);
    }

    @Step("Open the Drag tab")
    public DragScreen openDrag() {
        tap(drag);
        return new DragScreen(driver).waitUntilDisplayed(DragScreen.class);
    }

    @Step("Open the Webview tab")
    public WebViewScreen openWebView() {
        tap(webview);
        return new WebViewScreen(driver);
    }
}
