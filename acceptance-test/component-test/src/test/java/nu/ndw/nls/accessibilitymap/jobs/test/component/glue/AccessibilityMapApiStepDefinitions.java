package nu.ndw.nls.accessibilitymap.jobs.test.component.glue;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.jsonunit.core.Option;
import nu.ndw.nls.accessibilitymap.backend.openapi.model.v2.AccessibilityRequestJson;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.accessibilitymap.AccessibilityMapApiClient;
import nu.ndw.nls.springboot.test.component.driver.web.dto.Response;
import nu.ndw.nls.springboot.test.component.util.data.TestDataProvider;
import org.springframework.http.HttpHeaders;

@RequiredArgsConstructor
public class AccessibilityMapApiStepDefinitions {

    private final AccessibilityMapApiClient accessibilityMapApiClient;

    private final TestDataProvider testDataProvider;

    @When("request accessibility geojson for {word}")
    public void requestAccessibilityGeoJsonForV2(String requestFile) {
        AccessibilityRequestJson accessibilityRequest = testDataProvider.readFromFile(
                "api/accessibility/v2/request/",
                requestFile + ".json",
                AccessibilityRequestJson.class);
        accessibilityMapApiClient.getAccessibilityGeoJson(accessibilityRequest);
    }

    @Then("we expect accessibility geojson response {word}")
    public void expectAccessibilityGeoJsonResponseV2(String responseFile) {
        Response<AccessibilityRequestJson, String> actualResponse = accessibilityMapApiClient.getLastResponseForGetAccessibilityGeoJson();

        assertThat(actualResponse.containsError())
                .withFailMessage(
                        "Failed to get accessibility geojson. Error: %s with body: %s",
                        actualResponse.error(),
                        actualResponse.body())
                .isFalse();
        assertThat(actualResponse.headers().containsHeaderValue(HttpHeaders.CONTENT_ENCODING, "gzip")).isTrue();

        String expectedResponse = testDataProvider.readFromFile(
                "api/accessibility/v2/response",
                responseFile + ".geojson");

        assertThatJson(actualResponse.bodyAsString())
                // Ignore small floating point differences in coordinates local vs aks env
                .withTolerance(1e-6)
                .withOptions(Option.IGNORING_ARRAY_ORDER)
                .isEqualTo(expectedResponse);
    }

    @Then("we expect accessibility error response with status {int} and message {string}")
    public void expectAccessibilityErrorResponseV2(int expectedStatus, String expectedMessage) {
        Response<AccessibilityRequestJson, String> actualResponse = accessibilityMapApiClient.getLastResponseForGetAccessibilityGeoJson();

        assertThat(actualResponse.status().value()).isEqualTo(expectedStatus);
        assertThatJson(actualResponse.bodyAsString()).node("message").isEqualTo(expectedMessage);
    }

    @When("request accessibility geojson for {word} and expect result {word}")
    public void requestAccessibilityGeoJsonForV2AnVerifyTheResult(String requestFile, String responseFile) {
        await()
                .atMost(Duration.ofSeconds(20))
                .pollInterval(Duration.ofMillis(1000))
                .untilAsserted(() -> {
                    requestAccessibilityGeoJsonForV2(requestFile);
                    expectAccessibilityGeoJsonResponseV2(responseFile);
                });
    }
}
