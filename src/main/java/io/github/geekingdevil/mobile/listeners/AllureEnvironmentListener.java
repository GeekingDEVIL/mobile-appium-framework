package io.github.geekingdevil.mobile.listeners;

import io.github.geekingdevil.mobile.config.Config;
import io.github.geekingdevil.mobile.config.DeviceProfile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;

/** Writes environment.properties and categories.json into the Allure results directory once per suite. */
public class AllureEnvironmentListener implements ISuiteListener {

    private static final Logger LOG = LogManager.getLogger(AllureEnvironmentListener.class);

    @Override
    public void onFinish(ISuite suite) {
        Path results = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        try {
            Files.createDirectories(results);
            Properties env = new Properties();
            Config config = Config.get();
            env.setProperty("suite", suite.getName());
            env.setProperty("platform", config.value("platform", "n/a"));
            env.setProperty("target", config.target().name());
            config.find("profile").ifPresent(name -> {
                env.setProperty("profile", name);
                try {
                    DeviceProfile profile = DeviceProfile.load(name);
                    env.setProperty("device", profile.deviceName());
                    env.setProperty("os.version", profile.platformVersion());
                } catch (RuntimeException e) {
                    LOG.debug("Profile not loadable for environment file: {}", e.getMessage());
                }
            });
            env.setProperty("java.version", System.getProperty("java.version"));
            try (var out = Files.newOutputStream(results.resolve("environment.properties"))) {
                env.store(out, "mobile-appium-framework");
            }
            try (InputStream categories = getClass().getClassLoader().getResourceAsStream("allure/categories.json")) {
                if (categories != null) {
                    Files.copy(categories, results.resolve("categories.json"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            LOG.warn("Could not write Allure environment: {}", e.getMessage());
        }
    }
}
