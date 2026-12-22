package io.github.geekingdevil.mobile.driver;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Starts and stops a local Appium 2/3/4 server on a free port, one per JVM. The server binary is found the way
 * the Appium Java client documents it: {@code APPIUM_BINARY_PATH} (path to {@code appium/build/lib/main.js}) or
 * {@code NODE_BINARY_PATH} + a global {@code npm} install. Log goes to {@code target/appium.log}.
 */
public final class AppiumServerManager {

    private static final Logger LOG = LogManager.getLogger(AppiumServerManager.class);
    private static final AppiumServerManager INSTANCE = new AppiumServerManager();

    private AppiumDriverLocalService service;

    private AppiumServerManager() {
    }

    public static AppiumServerManager get() {
        return INSTANCE;
    }

    /** Whether a server can be started on this machine (binary resolvable). Cheap: no process is spawned. */
    public static boolean isAvailable() {
        if (System.getenv(AppiumServiceBuilder.APPIUM_PATH) != null) {
            return true;
        }
        return onPath("appium").isPresent();
    }

    static Optional<Path> onPath(String executable) {
        String path = System.getenv("PATH");
        if (path == null) {
            return Optional.empty();
        }
        for (String dir : path.split(File.pathSeparator)) {
            Path candidate = Path.of(dir, executable);
            if (Files.isExecutable(candidate)) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    public synchronized URL start() {
        if (service != null && service.isRunning()) {
            return service.getUrl();
        }
        File log = new File("target/appium.log");
        log.getParentFile().mkdirs();
        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingAnyFreePort()
                .withArgument(GeneralServerFlag.LOG_LEVEL, "info")
                .withArgument(GeneralServerFlag.RELAXED_SECURITY)
                .withLogFile(log);
        service = AppiumDriverLocalService.buildService(builder);
        service.start();
        LOG.info("Appium server started at {} (log: {})", service.getUrl(), log.getAbsolutePath());
        return service.getUrl();
    }

    public synchronized void stop() {
        if (service != null) {
            service.stop();
            LOG.info("Appium server stopped");
            service = null;
        }
    }

    public synchronized boolean isRunning() {
        return service != null && service.isRunning();
    }
}
