package io.github.geekingdevil.mobile.driver;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.config.DeviceProfile;
import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.config.Target;
import java.net.URL;
import java.time.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Capabilities;

/** Creates the right driver for the configured platform and target. */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static AppiumDriver create(Config config) {
        DeviceProfile profile = DeviceProfile.load(config.profile());
        Platform platform = profile.platform();
        if (platform != config.platform()) {
            throw new IllegalStateException("Profile '" + profile.name() + "' is " + platform
                    + " but -Dplatform=" + config.platform() + "; pick a matching profile");
        }
        Target target = config.target();
        Capabilities caps = CapabilityBuilder.build(profile, target, config);
        URL url = target == Target.LOCAL && config.startAppiumServer()
                ? AppiumServerManager.get().start()
                : CapabilityBuilder.remoteUrl(target, config);
        LOG.info("Creating {} session on {} with profile '{}'", platform, url, profile.name());

        AppiumDriver driver = platform == Platform.ANDROID
                ? new AndroidDriver(url, caps)
                : new IOSDriver(url, caps);
        // Explicit waits only: implicit waits make every negative check slow and interact badly with explicit ones.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        return driver;
    }
}
