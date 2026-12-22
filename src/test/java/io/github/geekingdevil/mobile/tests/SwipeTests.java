package io.github.geekingdevil.mobile.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.geekingdevil.mobile.gestures.Direction;
import io.github.geekingdevil.mobile.screens.SwipeScreen;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import java.util.Locale;
import org.testng.annotations.Test;

@Epic("Native demo app")
@Feature("Gestures")
public class SwipeTests extends BaseTest {

    @Test(groups = {"smoke", "gestures"})
    @Severity(SeverityLevel.CRITICAL)
    @Story("Horizontal swipe moves the carousel one card")
    public void swipeLeftAdvancesCarousel() {
        SwipeScreen swipe = tabBar.openSwipe();
        assertThat(swipe.activeCardTitle()).isEqualTo(SwipeScreen.CARD_TITLES.get(0).toUpperCase(Locale.ROOT));
        swipe.swipeCarousel(Direction.LEFT);
        assertThat(swipe.activeCardTitle()).isEqualTo(SwipeScreen.CARD_TITLES.get(1).toUpperCase(Locale.ROOT));
        swipe.swipeCarousel(Direction.RIGHT);
        assertThat(swipe.activeCardTitle()).isEqualTo(SwipeScreen.CARD_TITLES.get(0).toUpperCase(Locale.ROOT));
    }

    @Test(groups = {"regression", "gestures"})
    @Severity(SeverityLevel.NORMAL)
    @Story("Vertical scroll reaches content below the fold")
    public void verticalScrollReachesLogo() {
        assertThat(tabBar.openSwipe().scrollToLogo()).isTrue();
    }
}
