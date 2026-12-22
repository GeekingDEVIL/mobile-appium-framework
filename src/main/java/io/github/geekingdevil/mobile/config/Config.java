package io.github.geekingdevil.mobile.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Function;

/**
 * Single source of run configuration. Precedence, highest first:
 * <ol>
 *   <li>JVM system property, e.g. {@code -Dplatform=ios}</li>
 *   <li>Environment variable, {@code MOBILE_} + key upper-cased with dots as underscores, e.g. {@code MOBILE_APPIUM_URL}</li>
 *   <li>{@code config/default.properties} on the classpath</li>
 * </ol>
 * The class is immutable and safe to share; tests that need isolation build one with {@link #Config(Map, Map, Properties)}.
 */
public final class Config {

    public static final String ENV_PREFIX = "MOBILE_";
    private static final String DEFAULTS = "config/default.properties";
    private static volatile Config instance;

    private final Map<String, String> systemProperties;
    private final Map<String, String> environment;
    private final Properties defaults;

    Config(Map<String, String> systemProperties, Map<String, String> environment, Properties defaults) {
        this.systemProperties = Map.copyOf(systemProperties);
        this.environment = Map.copyOf(environment);
        this.defaults = defaults;
    }

    public static Config get() {
        Config local = instance;
        if (local == null) {
            synchronized (Config.class) {
                local = instance;
                if (local == null) {
                    local = fromRuntime();
                    instance = local;
                }
            }
        }
        return local;
    }

    static Config fromRuntime() {
        Map<String, String> sys = new java.util.HashMap<>();
        System.getProperties().forEach((k, v) -> sys.put(String.valueOf(k), String.valueOf(v)));
        return new Config(sys, System.getenv(), loadDefaults());
    }

    static Properties loadDefaults() {
        Properties props = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(DEFAULTS)) {
            if (in == null) {
                throw new IllegalStateException("Missing " + DEFAULTS + " on the classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return props;
    }

    public static String envKey(String key) {
        return ENV_PREFIX + key.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
    }

    /** Raw lookup with the documented precedence; empty when unset everywhere. */
    public Optional<String> find(String key) {
        String sys = systemProperties.get(key);
        if (sys != null && !sys.isBlank()) {
            return Optional.of(sys.trim());
        }
        String env = environment.get(envKey(key));
        if (env != null && !env.isBlank()) {
            return Optional.of(env.trim());
        }
        String def = defaults.getProperty(key);
        return def == null || def.isBlank() ? Optional.empty() : Optional.of(def.trim());
    }

    public String require(String key) {
        return find(key).orElseThrow(() -> new IllegalStateException(
                "Missing configuration '" + key + "': pass -D" + key + "=... or set " + envKey(key)));
    }

    public String value(String key, String fallback) {
        return find(key).orElse(fallback);
    }

    private <T> T parse(String key, String fallback, Function<String, T> parser) {
        String raw = value(key, fallback);
        try {
            return parser.apply(raw);
        } catch (RuntimeException e) {
            throw new IllegalStateException("Invalid value '" + raw + "' for '" + key + "'", e);
        }
    }

    // --- typed accessors -------------------------------------------------------------------------------------

    public Platform platform() {
        return Platform.from(require("platform"));
    }

    public Target target() {
        return Target.from(value("target", "local"));
    }

    /** Device profile name under {@code devices/<name>.json}. */
    public String profile() {
        return require("profile");
    }

    public URL appiumUrl() {
        String raw = value("appium.url", "http://127.0.0.1:4723");
        try {
            return URI.create(raw).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalStateException("Invalid appium.url '" + raw + "'", e);
        }
    }

    /** Whether the framework starts its own Appium server for {@link Target#LOCAL}. */
    public boolean startAppiumServer() {
        return parse("appium.start", "true", Boolean::parseBoolean);
    }

    /** Path (or URL) of the app under test; overrides the device profile's {@code app}. */
    public Optional<String> appPath() {
        return find("app.path");
    }

    public Duration explicitWait() {
        return Duration.ofSeconds(parse("wait.explicit.seconds", "15", Long::parseLong));
    }

    public Duration launchWait() {
        return Duration.ofSeconds(parse("wait.launch.seconds", "60", Long::parseLong));
    }

    public int retryCount() {
        return parse("retry.count", "1", Integer::parseInt);
    }

    public int maxSwipes() {
        return parse("gesture.max.swipes", "8", Integer::parseInt);
    }

    public String buildName() {
        return value("build.name", "local-" + System.getProperty("user.name", "dev"));
    }

    public Optional<String> cloudUser() {
        return find("cloud.user");
    }

    public Optional<String> cloudKey() {
        return find("cloud.key");
    }

    public String cloudRegion() {
        return value("cloud.region", "us-west-1");
    }
}
