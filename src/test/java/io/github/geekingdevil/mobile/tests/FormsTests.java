package io.github.geekingdevil.mobile.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.geekingdevil.mobile.alerts.NativeAlert;
import io.github.geekingdevil.mobile.screens.FormsScreen;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.time.Duration;
import org.testng.annotations.Test;

@Epic("Native demo app")
@Feature("Form components")
public class FormsTests extends BaseTest {

    @Test(groups = {"smoke", "forms"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Typed text is echoed below the field")
    public void typedTextIsEchoed() {
        FormsScreen forms = tabBar.openForms().typeText("Hello Appium");
        assertThat(forms.echoedText()).isEqualTo("Hello Appium");
    }

    @Test(groups = {"regression", "forms"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Switch toggles state and label")
    public void switchTogglesStateAndLabel() {
        FormsScreen forms = tabBar.openForms();
        boolean before = forms.isSwitchOn();
        String labelBefore = forms.switchText();
        forms.toggleSwitch();
        assertThat(forms.isSwitchOn()).isNotEqualTo(before);
        assertThat(forms.switchText()).isNotEqualTo(labelBefore);
        forms.toggleSwitch();
        assertThat(forms.isSwitchOn()).isEqualTo(before);
    }

    @Test(groups = {"regression", "forms"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Dropdown selection is reflected in the field")
    public void dropdownSelectionIsShown() {
        String choice = FormsScreen.DROPDOWN_OPTIONS.get(1);
        FormsScreen forms = tabBar.openForms().selectDropdown(choice);
        assertThat(forms.selectedDropdownValue()).isEqualTo(choice);
    }

    @Test(groups = {"smoke", "forms"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Active button opens an alert, inactive button does nothing")
    public void activeButtonOpensAlertAndInactiveDoesNot() {
        FormsScreen forms = tabBar.openForms();
        assertThat(forms.tapInactiveOpensAlert(Duration.ofSeconds(2))).as("inactive button opened an alert").isFalse();
        NativeAlert alert = forms.tapActive();
        assertThat(alert.title()).isEqualTo(FormsScreen.ACTIVE_ALERT_TITLE);
        assertThat(alert.message()).isEqualTo(FormsScreen.ACTIVE_ALERT_MESSAGE);
        alert.tap("OK");
        assertThat(NativeAlert.isPresent(driver)).isFalse();
    }
}
