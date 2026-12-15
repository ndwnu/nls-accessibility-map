package nu.ndw.nls.accessibilitymap.accessibility.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import com.graphhopper.routing.querygraph.QueryGraph;
import com.graphhopper.storage.index.Snap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.DirectionalSegment;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.RoadSection;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.RoadSectionFragment;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility.AccessibilityDestination;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility.AccessibilityRequest;
import nu.ndw.nls.accessibilitymap.accessibility.graphhopper.util.EdgeKeyResolver;
import nu.ndw.nls.accessibilitymap.accessibility.service.dto.AccessibilityNetwork;
import nu.ndw.nls.springboot.test.logging.LoggerExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccessibilityDestinationCalculatorTest {

    private static final int EDGE_KEY_WITHOUT_SEGMENT = 99;

    private AccessibilityDestinationCalculator accessibilityDestinationCalculator;

    @Mock
    private EdgeKeyResolver edgeKeyResolver;

    @Mock
    private AccessibilityNetwork accessibilityNetwork;

    @Mock
    private Snap destinationSnap;

    @Mock
    private QueryGraph queryGraph;

    @Mock
    private AccessibilityRequest accessibilityRequest;

    @RegisterExtension
    private final LoggerExtension loggerExtension = new LoggerExtension();

    @BeforeEach
    void setUp() {
        accessibilityDestinationCalculator = new AccessibilityDestinationCalculator(edgeKeyResolver);
    }

    @Test
    void find_ok_oneDirectionAccessible() {
        DirectionalSegment inaccessibleSegment = buildSegment(10, 1, false);
        DirectionalSegment accessibleSegment = buildSegment(11, 1, true);

        AccessibilityDestination destination = findWithSegments(inaccessibleSegment, accessibleSegment).orElseThrow();

        assertThat(destination.snap()).isSameAs(destinationSnap);
        assertThat(destination.directionalSegments()).containsExactly(inaccessibleSegment, accessibleSegment);
        assertThat(destination.accessibleInAnyDirection()).isTrue();
    }

    @Test
    void find_ok_noDirectionAccessible() {
        DirectionalSegment firstSegment = buildSegment(10, 1, false);
        DirectionalSegment secondSegment = buildSegment(11, 1, false);

        AccessibilityDestination destination = findWithSegments(firstSegment, secondSegment).orElseThrow();

        assertThat(destination.directionalSegments()).containsExactly(firstSegment, secondSegment);
        assertThat(destination.accessibleInAnyDirection()).isFalse();
    }

    @Test
    void find_ok_roadSectionsMeetingAtSnap() {
        DirectionalSegment leavingSegmentRoadSection1 = buildSegment(10, 1, false);
        DirectionalSegment arrivingSegmentRoadSection2 = buildSegment(21, 2, true);

        AccessibilityDestination destination = findWithSegments(leavingSegmentRoadSection1, arrivingSegmentRoadSection2).orElseThrow();

        assertThat(destination.directionalSegments()).containsExactly(leavingSegmentRoadSection1, arrivingSegmentRoadSection2);
        assertThat(destination.accessibleInAnyDirection()).isTrue();
    }

    @Test
    void find_ok_edgeKeysWithoutSegmentAreIgnored() {
        DirectionalSegment accessibleSegment = buildSegment(11, 1, true);

        AccessibilityDestination destination = findWithSegments(accessibleSegment).orElseThrow();

        assertThat(destination.directionalSegments()).containsExactly(accessibleSegment);
    }

    @Test
    void find_ok_noSegments() {
        assertThat(findWithSegments()).isEmpty();
    }

    @Test
    void find_ok_noEndLocation() {
        when(accessibilityNetwork.getDestination()).thenReturn(null);
        when(accessibilityRequest.hasEndLocation()).thenReturn(false);

        assertThat(accessibilityDestinationCalculator.find(accessibilityRequest, accessibilityNetwork, Map.of())).isEmpty();
    }

    @Test
    void find_ok_noDestinationSnap() {
        when(accessibilityNetwork.getDestination()).thenReturn(null);
        when(accessibilityRequest.hasEndLocation()).thenReturn(true);
        when(accessibilityRequest.endLocationLatitude()).thenReturn(3.0);
        when(accessibilityRequest.endLocationLongitude()).thenReturn(4.0);

        assertThat(accessibilityDestinationCalculator.find(accessibilityRequest, accessibilityNetwork, Map.of())).isEmpty();

        loggerExtension.containsLog(Level.ERROR, "Could not find a snap point for end location (3.0, 4.0).");
    }

    /**
     * Finds the destination for which the resolver returns the edge keys of the given segments, plus an extra edge key that has no segment,
     * as happens for the non-traversable direction of a one-way road.
     */
    private Optional<AccessibilityDestination> findWithSegments(DirectionalSegment... segments) {
        mockSnap();

        List<Integer> edgeKeys = new ArrayList<>();
        edgeKeys.add(EDGE_KEY_WITHOUT_SEGMENT);
        Map<Integer, DirectionalSegment> directionalSegmentsById = new HashMap<>();
        for (DirectionalSegment segment : segments) {
            edgeKeys.add(segment.getId());
            directionalSegmentsById.put(segment.getId(), segment);
        }
        when(edgeKeyResolver.findAllForSnap(destinationSnap, queryGraph)).thenReturn(edgeKeys);

        return accessibilityDestinationCalculator.find(accessibilityRequest, accessibilityNetwork, directionalSegmentsById);
    }

    private void mockSnap() {
        when(accessibilityNetwork.getDestination()).thenReturn(destinationSnap);
        when(accessibilityNetwork.getQueryGraph()).thenReturn(queryGraph);
    }

    private static DirectionalSegment buildSegment(int edgeKey, long roadSectionId, boolean accessible) {
        RoadSection roadSection = RoadSection.builder().id(roadSectionId).build();
        RoadSectionFragment roadSectionFragment = RoadSectionFragment.builder().id(edgeKey / 2).roadSection(roadSection).build();

        return DirectionalSegment.builder()
                .id(edgeKey)
                .accessible(accessible)
                .roadSectionFragment(roadSectionFragment)
                .build();
    }
}
