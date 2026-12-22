package io.github.geekingdevil.mobile.unit;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.geekingdevil.mobile.driver.AppiumServerManager;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

/**
 * Starts a real Appium server when one is installed (CI installs it with npm; locally set APPIUM_BINARY_PATH).
 * Skipped, not failed, when none is available so the unit suite stays runnable anywhere.
 */
public class AppiumServerManagerTest {

    @AfterClass(alwaysRun = true)
    public void stop() {
        AppiumServerManager.get().stop();
    }

    @Test
    public void startsOnAFreePortAndAnswersStatus() throws IOException, InterruptedException {
        if (!AppiumServerManager.isAvailable()) {
            throw new SkipException("No Appium binary on PATH or APPIUM_BINARY_PATH; skipping server start");
        }
        URL url = AppiumServerManager.get().start();
        assertThat(AppiumServerManager.get().isRunning()).isTrue();
        assertThat(url.getPort()).isNotEqualTo(4723).as("a free port, not the default");

        HttpClient client = HttpClient.newBuilder().proxy(java.net.ProxySelector.of(null)).build();
        HttpResponse<String> response = client.send(
                HttpRequest.newBuilder(URI.create(url + "status")).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        JsonNode body = new ObjectMapper().readTree(response.body());
        assertThat(body.at("/value/ready").asBoolean()).isTrue();
        assertThat(body.at("/value/build/version").asText()).matches("\\d+\\.\\d+\\.\\d+.*");

        assertThat(AppiumServerManager.get().start()).as("idempotent").isEqualTo(url);
        AppiumServerManager.get().stop();
        assertThat(AppiumServerManager.get().isRunning()).isFalse();
    }

    @Test
    public void isAvailableNeverThrows() {
        assertThat(AppiumServerManager.isAvailable()).isIn(true, false);
    }
}
