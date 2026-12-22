package io.github.geekingdevil.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.github.geekingdevil.mobile.alerts.NativeAlert;
import io.qameta.allure.Step;
import java.time.Duration;
import org.openqa.selenium.WebElement;

/** Login / Sign up form with client-side validation and a success alert. */
public class LoginScreen extends BaseScreen {

    public static final String EMAIL_ERROR = "Please enter a valid email address";
    public static final String PASSWORD_ERROR = "Please enter at least 8 characters";
    public static final String REPEAT_PASSWORD_ERROR = "Please enter the same password";
    public static final String LOGIN_SUCCESS_TITLE = "Success";
    public static final String LOGIN_SUCCESS_MESSAGE = "You are logged in!";
    public static final String SIGNUP_SUCCESS_MESSAGE = "You successfully signed up!";

    @AndroidFindBy(accessibility = "Login-screen")
    @iOSXCUITFindBy(accessibility = "Login-screen")
    private WebElement screen;

    // The two mode switches carry a React Native testID, not an accessibility label.
    @AndroidFindBy(xpath = "//*[@resource-id='login-container']")
    @iOSXCUITFindBy(accessibility = "login-container")
    private WebElement loginTab;

    @AndroidFindBy(xpath = "//*[@resource-id='sign-up-container']")
    @iOSXCUITFindBy(accessibility = "sign-up-container")
    private WebElement signUpTab;

    @AndroidFindBy(accessibility = "input-email")
    @iOSXCUITFindBy(accessibility = "input-email")
    private WebElement email;

    @AndroidFindBy(accessibility = "input-password")
    @iOSXCUITFindBy(accessibility = "input-password")
    private WebElement password;

    @AndroidFindBy(accessibility = "input-repeat-password")
    @iOSXCUITFindBy(accessibility = "input-repeat-password")
    private WebElement repeatPassword;

    @AndroidFindBy(accessibility = "button-LOGIN")
    @iOSXCUITFindBy(accessibility = "button-LOGIN")
    private WebElement loginButton;

    @AndroidFindBy(accessibility = "button-SIGN UP")
    @iOSXCUITFindBy(accessibility = "button-SIGN UP")
    private WebElement signUpButton;

    public LoginScreen(AppiumDriver driver) {
        super(driver);
    }

    @Override
    protected WebElement marker() {
        return screen;
    }

    @Step("Switch to the Sign up form")
    public LoginScreen switchToSignUp() {
        tap(signUpTab);
        visible(repeatPassword);
        return this;
    }

    @Step("Switch to the Login form")
    public LoginScreen switchToLogin() {
        tap(loginTab);
        visible(loginButton);
        return this;
    }

    @Step("Log in as {user}")
    public NativeAlert login(String user, String pass) {
        type(email, user);
        type(password, pass);
        hideKeyboard();
        tap(loginButton);
        return NativeAlert.waitFor(driver, timeout);
    }

    @Step("Submit the login form with email '{user}' and password '{pass}' expecting validation errors")
    public LoginScreen submitInvalidLogin(String user, String pass) {
        type(email, user);
        type(password, pass);
        hideKeyboard();
        tap(loginButton);
        return this;
    }

    @Step("Sign up as {user}")
    public NativeAlert signUp(String user, String pass, String confirm) {
        type(email, user);
        type(password, pass);
        type(repeatPassword, confirm);
        hideKeyboard();
        tap(signUpButton);
        return NativeAlert.waitFor(driver, timeout);
    }

    @Step("Submit the sign-up form expecting validation errors")
    public LoginScreen submitInvalidSignUp(String user, String pass, String confirm) {
        type(email, user);
        type(password, pass);
        type(repeatPassword, confirm);
        hideKeyboard();
        tap(signUpButton);
        return this;
    }

    public boolean hasError(String message) {
        return isPresent(text(message), Duration.ofSeconds(3));
    }
}
