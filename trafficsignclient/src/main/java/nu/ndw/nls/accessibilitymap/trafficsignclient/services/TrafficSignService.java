package nu.ndw.nls.accessibilitymap.trafficsignclient.services;

import io.github.resilience4j.retry.annotation.Retry;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.api.v1.CurrentStateApiClient;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.FeatureV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.MainSignFeatureCollectionV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.TrafficSignStatusJson;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TrafficSignService {

    private final CurrentStateApiClient currentStateApiClient;

    @Retry(name = "trafficSign")
    public List<FeatureV5Json> getTrafficSigns(Set<String> rvvCodes) {
        return findTrafficSignByRvvCodes(rvvCodes.stream()
                .sorted()
                .toList());
    }

    private List<FeatureV5Json> findTrafficSignByRvvCodes(List<String> rvvCodes) {
        ResponseEntity<MainSignFeatureCollectionV5Json> currentStateResponseEntity =
                currentStateApiClient.getCurrentState(
                    null,
                    null,
                    null,
                    null,
                    null,
                    rvvCodes,
                    null,
                    TrafficSignStatusJson.PLACED,
                    null,
                    null,
                    null);

        MainSignFeatureCollectionV5Json body = currentStateResponseEntity.getBody();
        if (body == null) {
            return Collections.emptyList();
        }

        return body.getFeatures();
    }
}
