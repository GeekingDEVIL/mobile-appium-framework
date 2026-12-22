package io.github.geekingdevil.mobile.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.geekingdevil.mobile.alerts.NativeAlert;
import io.github.geekingdevil.mobile.screens.LoginScreen;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("Native demo app")
@Feature("Login and sign up")
public class LoginTests extends BaseTest {

    @Test(groups = {"smoke", "login"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("Valid login shows a success alert")
    public void validLoginShowsSuccessAlert() {
        NativeAlert alert = tabBar.openLogin().login("qa@example.com", "Passw0rd!");
        assertThat(alert.title()).isEqualTo(LoginScreen.LOGIN_SUCCESS_TITLE);
        assertThat(alert.message()).isEqualTo(LoginScreen.LOGIN_SUCCESS_MESSAGE);
        alert.accept();
        assertThat(NativeAlert.isPresent(driver)).as("alert dismissed").isFalse();
    }

    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return new Object[][] {
            {"not-an-email", "Passw0rd!", LoginScreen.EMAIL_ERROR},
            {"qa@example.com", "short", LoginScreen.PASSWORD_ERROR},
            {"", "", LoginScreen.EMAIL_ERROR},
        };
    }

    @Test(groups = {"regression", "login"}, dataProvider = "invalidLogins")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Validation blocks a bad login")
    @Description("The form validates client-side and never shows the success alert for invalid input.")
    public void invalidLoginShowsValidationError(String email, String password, String expectedError) {
        LoginScreen login = tabBar.openLogin().submitInvalidLogin(email, password);
        assertThat(login.hasError(expectedError)).as("error '%s' shown", expectedError).isTrue();
        assertThat(NativeAlert.isPresent(driver)).as("no success alert").isFalse();
    }

    @Test(groups = {"regression", "login"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Sign up requires matching passwords")
    public void signUpRequiresMatchingPasswords() {
        LoginScreen login = tabBar.openLogin().switchToSignUp()
                .submitInvalidSignUp("qa@example.com", "Passw0rd!", "Passw0rd?");
        assertThat(login.hasError(LoginScreen.REPEAT_PASSWORD_ERROR)).isTrue();
    }

    @Test(groups = {"smoke", "login"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Valid sign up shows a success alert")
    public void validSignUpShowsSuccessAlert() {
        NativeAlert alert = tabBar.openLogin().switchToSignUp().signUp("new@example.com", "Passw0rd!", "Passw0rd!");
        assertThat(alert.message()).isEqualTo(LoginScreen.SIGNUP_SUCCESS_MESSAGE);
        alert.accept();
    }
}
