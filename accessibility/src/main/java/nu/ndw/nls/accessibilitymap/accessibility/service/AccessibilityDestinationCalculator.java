package nu.ndw.nls.accessibilitymap.accessibility.service;

import com.graphhopper.storage.index.Snap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.DirectionalSegment;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility.AccessibilityDestination;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility.AccessibilityRequest;
import nu.ndw.nls.accessibilitymap.accessibility.graphhopper.util.EdgeKeyResolver;
import nu.ndw.nls.accessibilitymap.accessibility.service.dto.AccessibilityNetwork;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccessibilityDestinationCalculator {

    private final EdgeKeyResolver edgeKeyResolver;

    public Optional<AccessibilityDestination> find(
            AccessibilityRequest accessibilityRequest,
            AccessibilityNetwork accessibilityNetwork,
            Map<Integer, DirectionalSegment> directionalSegmentsById
    ) {
        Snap destinationSnap = accessibilityNetwork.getDestination();

        if (destinationSnap == null) {
            if (accessibilityRequest.hasEndLocation()) {
                log.error(
                        "Could not find a snap point for end location ({}, {}).",
                        accessibilityRequest.endLocationLatitude(),
                        accessibilityRequest.endLocationLongitude()
                );
            }
            return Optional.empty();
        }

        List<DirectionalSegment> allConnectedDirectionalSegments =
                edgeKeyResolver.findAllForSnap(destinationSnap, accessibilityNetwork.getQueryGraph()).stream()
                        .map(directionalSegmentsById::get)
                        .filter(Objects::nonNull)
                        .toList();

        if (allConnectedDirectionalSegments.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new AccessibilityDestination(destinationSnap, allConnectedDirectionalSegments));
    }
}
