package io.github.geekingdevil.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.github.geekingdevil.mobile.alerts.NativeAlert;
import io.qameta.allure.Step;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Input, switch, dropdown and buttons. */
public class FormsScreen extends BaseScreen {

    public static final List<String> DROPDOWN_OPTIONS =
            List.of("webdriver.io is awesome", "Appium is awesome", "This app is awesome");
    public static final String ACTIVE_ALERT_TITLE = "This button is";
    public static final String ACTIVE_ALERT_MESSAGE = "This button is active";

    @AndroidFindBy(accessibility = "Forms-screen")
    @iOSXCUITFindBy(accessibility = "Forms-screen")
    private WebElement screen;

    @AndroidFindBy(accessibility = "text-input")
    @iOSXCUITFindBy(accessibility = "text-input")
    private WebElement textInput;

    @AndroidFindBy(accessibility = "input-text-result")
    @iOSXCUITFindBy(accessibility = "input-text-result")
    private WebElement textResult;

    @AndroidFindBy(accessibility = "switch")
    @iOSXCUITFindBy(accessibility = "switch")
    private WebElement toggle;

    @AndroidFindBy(accessibility = "switch-text")
    @iOSXCUITFindBy(accessibility = "switch-text")
    private WebElement toggleText;

    @AndroidFindBy(accessibility = "Dropdown")
    @iOSXCUITFindBy(accessibility = "Dropdown")
    private WebElement dropdown;

    @AndroidFindBy(accessibility = "button-Active")
    @iOSXCUITFindBy(accessibility = "button-Active")
    private WebElement activeButton;

    @AndroidFindBy(accessibility = "button-Inactive")
    @iOSXCUITFindBy(accessibility = "button-Inactive")
    private WebElement inactiveButton;

    public FormsScreen(AppiumDriver driver) {
        super(driver);
    }

    @Override
    protected WebElement marker() {
        return screen;
    }

    @Step("Type '{value}' into the input field")
    public FormsScreen typeText(String value) {
        type(textInput, value);
        hideKeyboard();
        return this;
    }

    public String echoedText() {
        return visible(textResult).getText();
    }

    @Step("Toggle the switch")
    public FormsScreen toggleSwitch() {
        tap(toggle);
        return this;
    }

    public String switchText() {
        return visible(toggleText).getText();
    }

    /** iOS exposes a UISwitch value of "1"/"0"; Android a checked attribute. */
    public boolean isSwitchOn() {
        return switch (platform) {
            case ANDROID -> Boolean.parseBoolean(visible(toggle).getAttribute("checked"));
            case IOS -> "1".equals(visible(toggle).getAttribute("value"));
        };
    }

    /**
     * The dropdown is react-native-picker-select: a dialog of options on Android, a picker wheel on iOS.
     * Two different native widgets, one framework method.
     */
    @Step("Select '{label}' from the dropdown")
    public FormsScreen selectDropdown(String label) {
        tap(dropdown);
        switch (platform) {
            case ANDROID -> visible(By.xpath("//android.widget.CheckedTextView[@text=" + quote(label) + "]")).click();
            case IOS -> {
                visible(By.className("XCUIElementTypePickerWheel")).sendKeys(label);
                visible(By.xpath("//XCUIElementTypeButton[@name='Done']")).click();
            }
        }
        return this;
    }

    public String selectedDropdownValue() {
        return visible(dropdown).getText();
    }

    @Step("Tap the Active button")
    public NativeAlert tapActive() {
        tap(activeButton);
        return NativeAlert.waitFor(driver, timeout);
    }

    public boolean isInactiveButtonEnabled() {
        return visible(inactiveButton).isEnabled();
    }

    private static String quote(String s) {
        return io.github.geekingdevil.mobile.util.Locators.xpathLiteral(s);
    }
}
