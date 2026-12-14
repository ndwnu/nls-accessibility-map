package nu.ndw.nls.accessibilitymap.accessibility.service;

import static nu.ndw.nls.routingmapmatcher.network.model.Link.WAY_ID_KEY;

import com.graphhopper.routing.util.EncodingManager;
import com.graphhopper.storage.index.Snap;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.DirectionalSegment;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.RoadSection;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility.AccessibilityRequest;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility.DestinationAccessibility;
import nu.ndw.nls.accessibilitymap.accessibility.graphhopper.util.EdgeKeyResolver;
import nu.ndw.nls.accessibilitymap.accessibility.service.dto.AccessibilityNetwork;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DestinationAccessibilityCalculator {

    private final EdgeKeyResolver edgeKeyResolver;

    public Optional<DestinationAccessibility> find(
            AccessibilityRequest accessibilityRequest,
            AccessibilityNetwork accessibilityNetwork,
            Collection<RoadSection> combinedRoadSections
    ) {
        if (!accessibilityRequest.hasEndLocation()) {
            return Optional.empty();
        }

        Optional<Snap> destinationSnap = Optional.ofNullable(accessibilityNetwork.getDestination());

        if (destinationSnap.isEmpty()) {
            log.error(
                    "Could not find a snap point for end location ({}, {}).",
                    accessibilityRequest.endLocationLatitude(),
                    accessibilityRequest.endLocationLongitude()
            );
            return Optional.empty();
        }

        Snap destinationSnapPoint = destinationSnap.get();
        EncodingManager encodingManager = accessibilityNetwork.getNetworkData().getNetworkGraphHopper().getEncodingManager();

        int roadSectionId = destinationSnapPoint.getClosestEdge().get(encodingManager.getIntEncodedValue(WAY_ID_KEY));
        List<Integer> arrivingEdgeKeys = edgeKeyResolver.findArrivingForSnap(
                destinationSnapPoint,
                accessibilityNetwork.getQueryGraph(),
                encodingManager);

        // The request has no direction, so the destination is accessible if it can be reached from any direction.
        return combinedRoadSections.stream()
                .filter(roadSection -> roadSection.getId() == roadSectionId)
                .findFirst()
                .flatMap(roadSection -> {
                    List<DirectionalSegment> arrivingSegments = arrivingEdgeKeys.stream()
                            .map(roadSection::findDirectionalSegmentById)
                            .flatMap(Optional::stream)
                            .toList();

                    if (arrivingSegments.isEmpty()) {
                        return Optional.empty();
                    }
                    return Optional.of(new DestinationAccessibility(
                            roadSection.getId(),
                            arrivingSegments.stream().anyMatch(DirectionalSegment::isAccessible)));
                });
    }
}
