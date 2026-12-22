package io.github.geekingdevil.mobile.driver;

import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.config.DeviceProfile;
import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.config.Target;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.openqa.selenium.Capabilities;

/**
 * Turns a {@link DeviceProfile} into W3C capabilities for the chosen {@link Target}. Device profiles are written
 * once in plain Appium terms; the cloud-specific wrapping ({@code bstack:options}, {@code sauce:options}) and the
 * credentials live here, so switching from the emulator to a device farm is a single {@code -Dtarget} flag.
 */
public final class CapabilityBuilder {

    /** Keys that BrowserStack expects inside bstack:options rather than as appium: capabilities. */
    static final Set<String> BROWSERSTACK_OPTION_KEYS = Set.of("deviceName", "platformVersion");

    private CapabilityBuilder() {
    }

    public static Capabilities build(DeviceProfile profile, Target target, Config config) {
        Map<String, Object> caps = new LinkedHashMap<>(profile.capabilities());
        caps.putIfAbsent("automationName", profile.platform().automationName());
        caps.putIfAbsent("newCommandTimeout", 180);
        config.appPath().ifPresent(app -> caps.put("app", app));

        return switch (target) {
            case LOCAL -> local(profile.platform(), caps);
            case BROWSERSTACK -> browserStack(profile, caps, config);
            case SAUCELABS -> sauceLabs(profile, caps, config);
        };
    }

    public static URL remoteUrl(Target target, Config config) {
        String url = switch (target) {
            case LOCAL -> config.appiumUrl().toString();
            case BROWSERSTACK -> "https://hub-cloud.browserstack.com/wd/hub";
            case SAUCELABS -> "https://ondemand." + config.cloudRegion() + ".saucelabs.com/wd/hub";
        };
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Capabilities local(Platform platform, Map<String, Object> caps) {
        return platform == Platform.ANDROID ? new UiAutomator2Options(caps) : new XCUITestOptions(caps);
    }

    private static Capabilities browserStack(DeviceProfile profile, Map<String, Object> caps, Config config) {
        Map<String, Object> bstack = new LinkedHashMap<>();
        bstack.put("userName", config.cloudUser().orElseThrow(() -> missing("cloud.user")));
        bstack.put("accessKey", config.cloudKey().orElseThrow(() -> missing("cloud.key")));
        bstack.put("projectName", "mobile-appium-framework");
        bstack.put("buildName", config.buildName());
        bstack.put("sessionName", profile.name());
        bstack.put("debug", true);
        bstack.put("networkLogs", true);
        for (String key : BROWSERSTACK_OPTION_KEYS) {
            Object value = caps.remove(key);
            if (value != null) {
                bstack.put(key.equals("platformVersion") ? "osVersion" : key, value);
            }
        }
        caps.put("bstack:options", bstack);
        return local(profile.platform(), caps);
    }

    private static Capabilities sauceLabs(DeviceProfile profile, Map<String, Object> caps, Config config) {
        Map<String, Object> sauce = new LinkedHashMap<>();
        sauce.put("username", config.cloudUser().orElseThrow(() -> missing("cloud.user")));
        sauce.put("accessKey", config.cloudKey().orElseThrow(() -> missing("cloud.key")));
        sauce.put("build", config.buildName());
        sauce.put("name", profile.name());
        sauce.put("appiumVersion", "latest");
        caps.put("sauce:options", sauce);
        return local(profile.platform(), caps);
    }

    private static IllegalStateException missing(String key) {
        return new IllegalStateException("Cloud target needs '" + key + "' (-D" + key + " or " + Config.envKey(key) + ")");
    }
}
