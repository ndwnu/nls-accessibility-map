package nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility;

import com.graphhopper.storage.index.Snap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.DirectionalSegment;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.RoadSection;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.RoadSectionFragment;

public record AccessibilityDestination(
        Snap snap,
        List<DirectionalSegment> directionalSegments) {

    public AccessibilityDestination {
        if (directionalSegments == null || directionalSegments.isEmpty()) {
            throw new IllegalArgumentException("A destination needs at least one directional segment");
        }
    }

    /**
     * Accessibility considers all segments, not just incoming ones, in case the destination only has outgoing segments (which then by
     * definition have been marked as inaccessible by the algorithm).
     */
    public boolean accessibleInAnyDirection() {
        return directionalSegments.stream().anyMatch(DirectionalSegment::isAccessible);
    }

    /**
     * Road sections connected to the destination through which it is accessible. The destination is only connected to multiple road
     * sections if it's located on an NWB junction.
     */
    public Set<RoadSection> accessibleRoadSections() {
        return directionalSegments.stream()
                .filter(DirectionalSegment::isAccessible)
                .map(DirectionalSegment::getRoadSectionFragment)
                .map(RoadSectionFragment::getRoadSection)
                .collect(Collectors.toSet());
    }

    /**
     * Road sections connected to the destination through which it is not accessible. The destination is only connected to multiple road
     * sections if it's located on an NWB junction.
     */
    public Set<RoadSection> inaccessibleRoadSections() {
        Set<RoadSection> accessibleRoadSections = accessibleRoadSections();

        return directionalSegments.stream()
                .map(DirectionalSegment::getRoadSectionFragment)
                .map(RoadSectionFragment::getRoadSection)
                .filter(roadSection -> !accessibleRoadSections.contains(roadSection))
                .collect(Collectors.toSet());
    }
}
