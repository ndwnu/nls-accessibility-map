package nu.ndw.nls.accessibilitymap.trafficsignclient.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.api.v1.CurrentStateApiClient;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.FeatureV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.MainSignFeatureCollectionV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.TrafficSignStatusJson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class TrafficSignServiceTest {

    @Mock
    private CurrentStateApiClient currentStateApiClient;

    @InjectMocks
    private TrafficSignService trafficSignService;

    @Mock
    private ResponseEntity<MainSignFeatureCollectionV5Json> currentStateResponseEntity;

    @Mock
    private MainSignFeatureCollectionV5Json mainSignFeatureCollectionV5Json;

    @Mock
    private List<FeatureV5Json> features;

    @Test
    void getTrafficSigns() {
        when(currentStateApiClient.getCurrentState(
                null,
                null,
                null,
                null,
                null,
                List.of("C4", "C7"),
                null,
                TrafficSignStatusJson.PLACED,
                null,
                null,
                null)).thenReturn(currentStateResponseEntity);

        when(currentStateResponseEntity.getBody()).thenReturn(mainSignFeatureCollectionV5Json);

        when(mainSignFeatureCollectionV5Json.getFeatures()).thenReturn(features);

        assertThat(trafficSignService.getTrafficSigns(Set.of("C7", "C4")))
                .isEqualTo(features);
    }

    @Test
    void getTrafficSigns_noBody() {
        when(currentStateApiClient.getCurrentState(
                null,
                null,
                null,
                null,
                null,
                List.of("C4", "C7"),
                null,
                TrafficSignStatusJson.PLACED,
                null,
                null,
                null)).thenReturn(currentStateResponseEntity);

        when(currentStateResponseEntity.getBody()).thenReturn(null);

        assertThat(trafficSignService.getTrafficSigns(Set.of("C7", "C4")))
                .isEmpty();
    }
}
