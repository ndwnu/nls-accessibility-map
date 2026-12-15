package nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility;

import com.graphhopper.storage.index.Snap;
import java.util.List;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.DirectionalSegment;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.RoadSection;

public record AccessibilityDestination(
        Snap snap,
        List<DirectionalSegment> directionalSegments ) {

    public boolean accessibleInAnyDirection() {
        return directionalSegments.stream().anyMatch(DirectionalSegment::isAccessible);
    }

    public RoadSection roadSection() {
        return directionalSegments.getFirst().getRoadSectionFragment().getRoadSection();
    }
}
