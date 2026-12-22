package io.github.geekingdevil.mobile.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.config.Target;
import java.lang.reflect.Constructor;
import java.time.Duration;
import java.util.Map;
import java.util.Properties;
import org.testng.annotations.Test;

public class ConfigTest {

    private static Config config(Map<String, String> sys, Map<String, String> env, Map<String, String> defaults) {
        try {
            Properties props = new Properties();
            props.putAll(defaults);
            Constructor<Config> ctor = Config.class.getDeclaredConstructor(Map.class, Map.class, Properties.class);
            ctor.setAccessible(true);
            return ctor.newInstance(sys, env, props);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @Test
    public void systemPropertyBeatsEnvironmentBeatsDefaults() {
        Config c = config(Map.of("platform", "ios"), Map.of("MOBILE_PLATFORM", "android"), Map.of("platform", "android"));
        assertThat(c.platform()).isEqualTo(Platform.IOS);
        c = config(Map.of(), Map.of("MOBILE_PLATFORM", "ios"), Map.of("platform", "android"));
        assertThat(c.platform()).isEqualTo(Platform.IOS);
        c = config(Map.of(), Map.of(), Map.of("platform", "android"));
        assertThat(c.platform()).isEqualTo(Platform.ANDROID);
    }

    @Test
    public void blankValuesFallThrough() {
        Config c = config(Map.of("target", " "), Map.of("MOBILE_TARGET", ""), Map.of("target", "browserstack"));
        assertThat(c.target()).isEqualTo(Target.BROWSERSTACK);
    }

    @Test
    public void envKeyMapsDotsAndDashes() {
        assertThat(Config.envKey("appium.url")).isEqualTo("MOBILE_APPIUM_URL");
        assertThat(Config.envKey("wait.explicit.seconds")).isEqualTo("MOBILE_WAIT_EXPLICIT_SECONDS");
        assertThat(Config.envKey("cloud-key")).isEqualTo("MOBILE_CLOUD_KEY");
    }

    @Test
    public void typedAccessorsParseAndValidate() {
        Config c = config(Map.of("wait.explicit.seconds", "7", "retry.count", "3", "appium.start", "false",
                "appium.url", "http://appium:4723"), Map.of(), Map.of());
        assertThat(c.explicitWait()).isEqualTo(Duration.ofSeconds(7));
        assertThat(c.retryCount()).isEqualTo(3);
        assertThat(c.startAppiumServer()).isFalse();
        assertThat(c.appiumUrl().toString()).isEqualTo("http://appium:4723");

        Config bad = config(Map.of("retry.count", "many"), Map.of(), Map.of());
        assertThatThrownBy(bad::retryCount).isInstanceOf(IllegalStateException.class).hasMessageContaining("retry.count");
    }

    @Test
    public void missingRequiredKeyNamesBothWaysToSetIt() {
        Config c = config(Map.of(), Map.of(), Map.of());
        assertThatThrownBy(c::profile).hasMessageContaining("-Dprofile").hasMessageContaining("MOBILE_PROFILE");
    }

    @Test
    public void shippedDefaultsAreComplete() {
        Config c = Config.get();
        assertThat(c.platform()).isEqualTo(Platform.ANDROID);
        assertThat(c.target()).isEqualTo(Target.LOCAL);
        assertThat(c.profile()).isNotBlank();
        assertThat(c.explicitWait()).isPositive();
        assertThat(c.maxSwipes()).isPositive();
    }

    @Test
    public void enumsRejectUnknownValuesWithHelp() {
        assertThatThrownBy(() -> Platform.from("windows")).hasMessageContaining("android|ios");
        assertThatThrownBy(() -> Target.from("lambdatest")).hasMessageContaining("browserstack");
        assertThat(Target.from(null)).isEqualTo(Target.LOCAL);
        assertThat(Target.from("BS")).isEqualTo(Target.BROWSERSTACK);
    }
}
