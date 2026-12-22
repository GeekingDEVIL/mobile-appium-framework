package io.github.geekingdevil.mobile.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A device profile is a JSON file of Appium capabilities under {@code devices/<name>.json}. Values may contain
 * {@code ${VAR}} or {@code ${VAR:-default}} placeholders, resolved from system properties then environment
 * variables, so the same profile serves a laptop, CI and Docker with different app paths.
 */
public record DeviceProfile(String name, Map<String, Object> capabilities) {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([A-Za-z0-9_.]+)(?::-([^}]*))?}");

    public DeviceProfile {
        Objects.requireNonNull(name, "name");
        capabilities = Map.copyOf(capabilities);
        if (!capabilities.containsKey("platformName")) {
            throw new IllegalArgumentException("Device profile '" + name + "' has no platformName");
        }
    }

    public static DeviceProfile load(String name) {
        return load(name, key -> {
            String sys = System.getProperty(key);
            return sys != null ? sys : System.getenv(key);
        });
    }

    /** Load with an explicit placeholder resolver (used by tests). */
    public static DeviceProfile load(String name, Function<String, String> resolver) {
        String path = "devices/" + name + ".json";
        try (InputStream in = DeviceProfile.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalArgumentException("Unknown device profile '" + name + "' (no " + path + " on the classpath)");
            }
            Map<String, Object> raw = MAPPER.readValue(in, new TypeReference<LinkedHashMap<String, Object>>() { });
            return new DeviceProfile(name, resolve(raw, resolver));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read device profile " + path, e);
        }
    }

    public Platform platform() {
        return Platform.from(String.valueOf(capabilities.get("platformName")));
    }

    public String deviceName() {
        return String.valueOf(capabilities.getOrDefault("deviceName", "unknown-device"));
    }

    public String platformVersion() {
        return String.valueOf(capabilities.getOrDefault("platformVersion", ""));
    }

    public static Map<String, Object> resolve(Map<String, Object> raw, Function<String, String> resolver) {
        Map<String, Object> out = new LinkedHashMap<>();
        raw.forEach((key, value) -> out.put(key, value instanceof String s ? substitute(s, resolver) : value));
        return out;
    }

    public static String substitute(String value, Function<String, String> resolver) {
        Matcher matcher = PLACEHOLDER.matcher(value);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String resolved = resolver.apply(matcher.group(1));
            if (resolved == null) {
                resolved = matcher.group(2);
            }
            if (resolved == null) {
                throw new IllegalStateException("Unresolved placeholder ${" + matcher.group(1) + "} in device profile");
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(resolved));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
