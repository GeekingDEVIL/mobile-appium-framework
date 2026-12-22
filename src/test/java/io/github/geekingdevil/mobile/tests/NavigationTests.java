package io.github.geekingdevil.mobile.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.geekingdevil.mobile.screens.FormsScreen;
import io.github.geekingdevil.mobile.screens.HomeScreen;
import io.github.geekingdevil.mobile.screens.LoginScreen;
import io.github.geekingdevil.mobile.util.AppLifecycle;
import io.github.geekingdevil.mobile.util.DeepLink;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic("Native demo app")
@Feature("Navigation and app lifecycle")
public class NavigationTests extends BaseTest {

    @Test(groups = {"smoke", "navigation"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("App launches on the Home screen")
    public void appLaunchesOnHome() {
        assertThat(new HomeScreen(driver).isDisplayed()).isTrue();
    }

    @Test(groups = {"regression", "navigation"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Deep links open the right screen")
    public void deepLinkOpensForms() {
        DeepLink.open(driver, "wdio://forms", appId());
        assertThat(new FormsScreen(driver).waitUntilDisplayed(FormsScreen.class).isDisplayed()).isTrue();
        DeepLink.open(driver, "wdio://login", appId());
        assertThat(new LoginScreen(driver).waitUntilDisplayed(LoginScreen.class).isDisplayed()).isTrue();
    }

    @Test(groups = {"regression", "navigation"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Backgrounding keeps state")
    public void backgroundAndForegroundKeepsScreenState() {
        FormsScreen forms = tabBar.openForms().typeText("persist me");
        app().background(2);
        assertThat(app().state()).isEqualTo(AppLifecycle.RUNNING_IN_FOREGROUND);
        assertThat(forms.waitUntilDisplayed(FormsScreen.class).echoedText()).isEqualTo("persist me");
    }

    @Test(groups = {"regression", "navigation"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Terminate and relaunch")
    public void terminateAndRelaunchStartsFresh() {
        tabBar.openForms().typeText("gone after restart");
        app().terminate();
        assertThat(app().state()).isIn(AppLifecycle.NOT_RUNNING, AppLifecycle.RUNNING_IN_BACKGROUND_SUSPENDED);
        app().activate();
        assertThat(new HomeScreen(driver).waitUntilDisplayed(HomeScreen.class).isDisplayed()).isTrue();
    }
}
