package io.github.geekingdevil.mobile.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.config.DeviceProfile;
import io.github.geekingdevil.mobile.config.Target;
import io.github.geekingdevil.mobile.driver.CapabilityBuilder;
import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.Properties;
import org.openqa.selenium.Capabilities;
import org.testng.annotations.Test;

public class CapabilityBuilderTest {

    private static Config config(Map<String, String> sys) {
        try {
            Constructor<Config> ctor = Config.class.getDeclaredConstructor(Map.class, Map.class, Properties.class);
            ctor.setAccessible(true);
            return ctor.newInstance(sys, Map.of(), new Properties());
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static DeviceProfile android() {
        return DeviceProfile.load("android-emulator", k -> null);
    }

    private static DeviceProfile ios() {
        return DeviceProfile.load("ios-simulator", k -> null);
    }

    @Test
    public void localAndroidProducesUiAutomator2OptionsWithAppiumPrefixes() {
        Capabilities caps = CapabilityBuilder.build(android(), Target.LOCAL, config(Map.of()));
        assertThat(caps).isInstanceOf(UiAutomator2Options.class);
        assertThat(caps.getCapability("platformName")).hasToString("ANDROID");
        assertThat(String.valueOf(caps.getCapability("appium:automationName"))).isEqualToIgnoringCase("UiAutomator2");
        assertThat(caps.getCapability("appium:appPackage")).isEqualTo("com.wdiodemoapp");
        assertThat(caps.getCapability("appium:app")).isEqualTo("apps/android.wdio.native.app.v2.2.0.apk");
        assertThat(caps.getCapability("appium:newCommandTimeout")).isNotNull();
    }

    @Test
    public void localIosProducesXcuiTestOptions() {
        Capabilities caps = CapabilityBuilder.build(ios(), Target.LOCAL, config(Map.of()));
        assertThat(caps).isInstanceOf(XCUITestOptions.class);
        assertThat(String.valueOf(caps.getCapability("appium:automationName"))).isEqualToIgnoringCase("XCUITest");
        assertThat(caps.getCapability("appium:bundleId")).isEqualTo("org.wdiodemoapp");
    }

    @Test
    public void appPathFromConfigOverridesProfile() {
        Capabilities caps = CapabilityBuilder.build(android(), Target.LOCAL, config(Map.of("app.path", "/ci/build.apk")));
        assertThat(caps.getCapability("appium:app")).isEqualTo("/ci/build.apk");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void browserStackWrapsCredentialsAndDeviceInBstackOptions() {
        Config cfg = config(Map.of("cloud.user", "alice", "cloud.key", "k3y", "build.name", "build-7"));
        Capabilities caps = CapabilityBuilder.build(DeviceProfile.load("android-browserstack", k -> null), Target.BROWSERSTACK, cfg);
        Map<String, Object> bstack = (Map<String, Object>) caps.getCapability("bstack:options");
        assertThat(bstack).containsEntry("userName", "alice").containsEntry("accessKey", "k3y")
                .containsEntry("buildName", "build-7").containsEntry("deviceName", "Google Pixel 8")
                .containsEntry("osVersion", "14.0");
        assertThat(caps.getCapability("appium:deviceName")).as("moved into bstack:options").isNull();
        assertThat(caps.getCapability("appium:app")).hasToString("bs://replace-with-uploaded-app-id");
        assertThat(CapabilityBuilder.remoteUrl(Target.BROWSERSTACK, cfg).getHost()).isEqualTo("hub-cloud.browserstack.com");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void sauceLabsWrapsCredentialsAndUsesRegion() {
        Config cfg = config(Map.of("cloud.user", "bob", "cloud.key", "s3cret", "cloud.region", "eu-central-1"));
        Capabilities caps = CapabilityBuilder.build(ios(), Target.SAUCELABS, cfg);
        Map<String, Object> sauce = (Map<String, Object>) caps.getCapability("sauce:options");
        assertThat(sauce).containsEntry("username", "bob").containsEntry("accessKey", "s3cret").containsKey("build");
        assertThat(CapabilityBuilder.remoteUrl(Target.SAUCELABS, cfg).getHost()).isEqualTo("ondemand.eu-central-1.saucelabs.com");
    }

    @Test
    public void cloudTargetsWithoutCredentialsFailWithGuidance() {
        assertThatThrownBy(() -> CapabilityBuilder.build(android(), Target.BROWSERSTACK, config(Map.of())))
                .hasMessageContaining("cloud.user").hasMessageContaining("MOBILE_CLOUD_USER");
    }

    @Test
    public void localUrlComesFromConfig() {
        assertThat(CapabilityBuilder.remoteUrl(Target.LOCAL, config(Map.of("appium.url", "http://10.0.0.5:4724"))).getPort())
                .isEqualTo(4724);
    }
}
