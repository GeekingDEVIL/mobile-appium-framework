package io.github.geekingdevil.mobile.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.geekingdevil.mobile.config.DeviceProfile;
import io.github.geekingdevil.mobile.config.Platform;
import java.util.Map;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class DeviceProfileTest {

    @DataProvider(name = "profiles")
    public Object[][] profiles() {
        return new Object[][] {
            {"android-emulator", Platform.ANDROID},
            {"android-device", Platform.ANDROID},
            {"android-browserstack", Platform.ANDROID},
            {"ios-simulator", Platform.IOS},
            {"ios-browserstack", Platform.IOS},
        };
    }

    @Test(dataProvider = "profiles")
    public void everyShippedProfileLoadsWithOnlyDefaults(String name, Platform platform) {
        DeviceProfile profile = DeviceProfile.load(name, key -> key.equals("ANDROID_UDID") ? "emulator-5554" : null);
        assertThat(profile.platform()).isEqualTo(platform);
        assertThat(profile.capabilities()).containsKeys("platformName", "automationName", "deviceName", "app");
        assertThat(profile.capabilities().get("automationName")).isEqualTo(platform.automationName());
        assertThat(profile.capabilities().values()).noneMatch(v -> String.valueOf(v).contains("${"));
    }

    @Test
    public void placeholdersResolveFromResolverThenDefault() {
        assertThat(DeviceProfile.substitute("${APP_PATH:-apps/app.apk}", k -> null)).isEqualTo("apps/app.apk");
        assertThat(DeviceProfile.substitute("${APP_PATH:-apps/app.apk}", k -> "/ci/app.apk")).isEqualTo("/ci/app.apk");
        assertThat(DeviceProfile.substitute("v${MAJOR:-1}.${MINOR:-2}", k -> k.equals("MINOR") ? "9" : null)).isEqualTo("v1.9");
        assertThat(DeviceProfile.substitute("no placeholders", k -> null)).isEqualTo("no placeholders");
    }

    @Test
    public void unresolvedPlaceholderWithoutDefaultFailsLoudly() {
        assertThatThrownBy(() -> DeviceProfile.substitute("${ANDROID_UDID}", k -> null))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("ANDROID_UDID");
    }

    @Test
    public void nonStringValuesAreKeptAsIs() {
        Map<String, Object> resolved = DeviceProfile.resolve(Map.of("autoGrantPermissions", true, "timeout", 90000), k -> null);
        assertThat(resolved).containsEntry("autoGrantPermissions", true).containsEntry("timeout", 90000);
    }

    @Test
    public void unknownProfileAndMissingPlatformAreRejected() {
        assertThatThrownBy(() -> DeviceProfile.load("nope")).hasMessageContaining("devices/nope.json");
        assertThatThrownBy(() -> new DeviceProfile("x", Map.of("deviceName", "Pixel"))).hasMessageContaining("platformName");
    }
}
