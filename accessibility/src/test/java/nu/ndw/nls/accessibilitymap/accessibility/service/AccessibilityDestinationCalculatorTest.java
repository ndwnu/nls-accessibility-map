package nu.ndw.nls.accessibilitymap.accessibility.service;

import static nu.ndw.nls.routingmapmatcher.network.model.Link.WAY_ID_KEY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import com.graphhopper.routing.ev.IntEncodedValue;
import com.graphhopper.routing.querygraph.QueryGraph;
import com.graphhopper.routing.util.EncodingManager;
import com.graphhopper.storage.index.Snap;
import com.graphhopper.util.EdgeIteratorState;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.DirectionalSegment;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.RoadSection;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility.AccessibilityDestination;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility.AccessibilityRequest;
import nu.ndw.nls.accessibilitymap.accessibility.graphhopper.util.EdgeKeyResolver;
import nu.ndw.nls.accessibilitymap.accessibility.network.dto.NetworkData;
import nu.ndw.nls.accessibilitymap.accessibility.service.dto.AccessibilityNetwork;
import nu.ndw.nls.routingmapmatcher.network.NetworkGraphHopper;
import nu.ndw.nls.springboot.test.logging.LoggerExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccessibilityDestinationCalculatorTest {

    private static final int ROAD_SECTION_ID = 30;

    private static final int EDGE_KEY_WITHOUT_SEGMENT = 99;

    private AccessibilityDestinationCalculator accessibilityDestinationCalculator;

    @Mock
    private EdgeKeyResolver edgeKeyResolver;

    @Mock
    private AccessibilityRequest accessibilityRequest;

    @Mock
    private AccessibilityNetwork accessibilityNetwork;

    @Mock
    private NetworkData networkData;

    @Mock
    private NetworkGraphHopper networkGraphHopper;

    @Mock
    private EncodingManager encodingManager;

    @Mock
    private IntEncodedValue idIntEncodedValue;

    @Mock
    private Snap destinationSnap;

    @Mock
    private EdgeIteratorState closestEdge;

    @Mock
    private QueryGraph queryGraph;

    @Mock
    private RoadSection roadSection;

    @RegisterExtension
    private final LoggerExtension loggerExtension = new LoggerExtension();

    @BeforeEach
    void setUp() {
        accessibilityDestinationCalculator = new AccessibilityDestinationCalculator(edgeKeyResolver);
    }

    @Test
    void find_ok_oneArrivingSegmentAccessible() {
        DirectionalSegment inaccessibleSegment = DirectionalSegment.builder().id(10).accessible(false).build();
        DirectionalSegment accessibleSegment = DirectionalSegment.builder().id(11).accessible(true).build();

        assertThat(findWithArrivingSegments(inaccessibleSegment, accessibleSegment))
                .contains(new AccessibilityDestination(destinationSnap, List.of(inaccessibleSegment, accessibleSegment)));
    }

    @Test
    void find_ok_oneArrivingSegmentAccessible_regardlessOfOrder() {
        DirectionalSegment accessibleSegment = DirectionalSegment.builder().id(11).accessible(true).build();
        DirectionalSegment inaccessibleSegment = DirectionalSegment.builder().id(10).accessible(false).build();

        assertThat(findWithArrivingSegments(accessibleSegment, inaccessibleSegment))
                .contains(new AccessibilityDestination(destinationSnap, List.of(accessibleSegment, inaccessibleSegment)));
    }

    @Test
    void find_ok_noArrivingSegmentAccessible() {
        DirectionalSegment firstSegment = DirectionalSegment.builder().id(10).accessible(false).build();
        DirectionalSegment secondSegment = DirectionalSegment.builder().id(11).accessible(false).build();

        assertThat(findWithArrivingSegments(firstSegment, secondSegment))
                .contains(new AccessibilityDestination(destinationSnap, List.of(firstSegment, secondSegment)));
    }

    @Test
    void find_ok_arrivingEdgeKeyWithoutSegmentIsIgnored() {
        DirectionalSegment accessibleSegment = DirectionalSegment.builder().id(11).accessible(true).build();

        assertThat(findWithArrivingSegments(accessibleSegment))
                .contains(new AccessibilityDestination(destinationSnap, List.of(accessibleSegment)));
    }

    @Test
    void find_ok_noArrivingSegment() {
        assertThat(findWithArrivingSegments()).isEmpty();
    }

    @Test
    void find_ok_roadSectionNotInCombinedRoadSections() {
        mockSnap();
        when(edgeKeyResolver.findArrivingForSnap(destinationSnap, queryGraph, encodingManager)).thenReturn(List.of(10));
        when(roadSection.getId()).thenReturn(31L);

        assertThat(accessibilityDestinationCalculator.find(accessibilityRequest, accessibilityNetwork, List.of(roadSection))).isEmpty();
    }

    @Test
    void find_ok_noEndLocation() {
        when(accessibilityRequest.hasEndLocation()).thenReturn(false);

        assertThat(accessibilityDestinationCalculator.find(accessibilityRequest, accessibilityNetwork, List.of(roadSection))).isEmpty();
    }

    @Test
    void find_ok_noDestinationSnap() {
        when(accessibilityRequest.hasEndLocation()).thenReturn(true);
        when(accessibilityRequest.endLocationLatitude()).thenReturn(3.0);
        when(accessibilityRequest.endLocationLongitude()).thenReturn(4.0);
        when(accessibilityNetwork.getDestination()).thenReturn(null);

        assertThat(accessibilityDestinationCalculator.find(accessibilityRequest, accessibilityNetwork, List.of(roadSection))).isEmpty();

        loggerExtension.containsLog(
                Level.ERROR,
                "Could not find a snap point for end location (3.0, 4.0).");
    }

    /**
     * Finds the destination accessibility on a road section for which the resolver returns the keys of the given segments, plus an extra
     * arriving edge key that has no segment, as happens for the non-traversable direction of a one-way road.
     */
    private Optional<AccessibilityDestination> findWithArrivingSegments(DirectionalSegment... segments) {
        mockSnap();
        when(roadSection.getId()).thenReturn((long) ROAD_SECTION_ID);

        List<Integer> arrivingEdgeKeys = new ArrayList<>(List.of(EDGE_KEY_WITHOUT_SEGMENT));
        when(roadSection.findDirectionalSegmentById(EDGE_KEY_WITHOUT_SEGMENT)).thenReturn(Optional.empty());
        for (DirectionalSegment segment : segments) {
            arrivingEdgeKeys.add(segment.getId());
            when(roadSection.findDirectionalSegmentById(segment.getId())).thenReturn(Optional.of(segment));
        }
        when(edgeKeyResolver.findArrivingForSnap(destinationSnap, queryGraph, encodingManager)).thenReturn(arrivingEdgeKeys);

        return accessibilityDestinationCalculator.find(accessibilityRequest, accessibilityNetwork, List.of(roadSection));
    }

    private void mockSnap() {
        when(accessibilityRequest.hasEndLocation()).thenReturn(true);
        when(accessibilityNetwork.getDestination()).thenReturn(destinationSnap);
        when(accessibilityNetwork.getNetworkData()).thenReturn(networkData);
        when(accessibilityNetwork.getQueryGraph()).thenReturn(queryGraph);
        when(networkData.getNetworkGraphHopper()).thenReturn(networkGraphHopper);
        when(networkGraphHopper.getEncodingManager()).thenReturn(encodingManager);
        when(encodingManager.getIntEncodedValue(WAY_ID_KEY)).thenReturn(idIntEncodedValue);
        when(destinationSnap.getClosestEdge()).thenReturn(closestEdge);
        when(closestEdge.get(idIntEncodedValue)).thenReturn(ROAD_SECTION_ID);
    }
}
