package io.github.geekingdevil.mobile.unit;

import static org.assertj.core.api.Assertions.assertThat;

import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.github.geekingdevil.mobile.screens.BaseScreen;
import io.github.geekingdevil.mobile.screens.DragScreen;
import io.github.geekingdevil.mobile.screens.FormsScreen;
import io.github.geekingdevil.mobile.screens.HomeScreen;
import io.github.geekingdevil.mobile.screens.LoginScreen;
import io.github.geekingdevil.mobile.screens.SwipeScreen;
import io.github.geekingdevil.mobile.screens.TabBar;
import io.github.geekingdevil.mobile.screens.WebViewScreen;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import org.openqa.selenium.WebElement;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * The cross-platform promise, enforced: every element on every screen has a locator for both platforms, and
 * elements are never public (tests go through screen methods, not raw elements).
 */
public class ScreenContractTest {

    @DataProvider(name = "screens")
    public Object[][] screens() {
        return new Object[][] {
            {TabBar.class}, {HomeScreen.class}, {LoginScreen.class}, {FormsScreen.class},
            {SwipeScreen.class}, {DragScreen.class}, {WebViewScreen.class},
        };
    }

    @Test(dataProvider = "screens")
    public void everyElementHasAnAndroidAndAnIosLocator(Class<? extends BaseScreen> screen) {
        List<Field> elements = elementFields(screen);
        assertThat(elements).as("%s declares elements", screen.getSimpleName()).isNotEmpty();
        for (Field field : elements) {
            assertThat(field.isAnnotationPresent(AndroidFindBy.class))
                    .as("%s.%s has @AndroidFindBy", screen.getSimpleName(), field.getName()).isTrue();
            assertThat(field.isAnnotationPresent(iOSXCUITFindBy.class))
                    .as("%s.%s has @iOSXCUITFindBy", screen.getSimpleName(), field.getName()).isTrue();
            assertThat(Modifier.isPrivate(field.getModifiers()))
                    .as("%s.%s is private", screen.getSimpleName(), field.getName()).isTrue();
        }
    }

    @Test(dataProvider = "screens")
    public void everyScreenHasAPublicDriverConstructor(Class<? extends BaseScreen> screen) throws NoSuchMethodException {
        assertThat(Modifier.isPublic(screen.getConstructor(io.appium.java_client.AppiumDriver.class).getModifiers())).isTrue();
    }

    private static List<Field> elementFields(Class<?> type) {
        return java.util.Arrays.stream(type.getDeclaredFields())
                .filter(f -> !Modifier.isStatic(f.getModifiers()))
                .filter(f -> WebElement.class.isAssignableFrom(f.getType()) || List.class.isAssignableFrom(f.getType()))
                .toList();
    }
}
