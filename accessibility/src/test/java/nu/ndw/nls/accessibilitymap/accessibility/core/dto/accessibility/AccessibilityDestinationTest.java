package nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.graphhopper.storage.index.Snap;
import java.util.List;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.DirectionalSegment;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.RoadSection;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.RoadSectionFragment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccessibilityDestinationTest {

    @Mock
    private Snap snap;

    @Test
    void constructor_nullDirectionalSegments() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new AccessibilityDestination(snap, null))
                .withMessage("A destination needs at least one directional segment");
    }

    @Test
    void constructor_noDirectionalSegments() {
        List<DirectionalSegment> directionalSegments = List.of();

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new AccessibilityDestination(snap, directionalSegments))
                .withMessage("A destination needs at least one directional segment");
    }

    @ParameterizedTest
    @CsvSource(useHeadersInDisplayName = true, textBlock = """
            forward accessible, backward accessible,    expected accessible
            true,               true,                   true
            true,               false,                  true
            false,              true,                   true
            false,              false,                  false
            """)
    void accessibleInAnyDirection(boolean forwardAccessible, boolean backwardAccessible, boolean expectedAccessible) {
        AccessibilityDestination accessibilityDestination = new AccessibilityDestination(
                snap,
                List.of(
                        DirectionalSegment.builder().id(1).accessible(forwardAccessible).build(),
                        DirectionalSegment.builder().id(2).accessible(backwardAccessible).build()));

        assertThat(accessibilityDestination.accessibleInAnyDirection()).isEqualTo(expectedAccessible);
    }

    @Test
    void accessibleRoadSections_inaccessibleRoadSections() {
        RoadSection accessibleRoadSection = RoadSection.builder().id(10L).build();
        RoadSection partiallyAccessibleRoadSection = RoadSection.builder().id(20L).build();
        RoadSection inaccessibleRoadSection = RoadSection.builder().id(30L).build();

        AccessibilityDestination accessibilityDestination = new AccessibilityDestination(
                snap,
                List.of(
                        buildSegment(1, accessibleRoadSection, true),
                        buildSegment(2, accessibleRoadSection, true),
                        buildSegment(3, partiallyAccessibleRoadSection, true),
                        buildSegment(4, partiallyAccessibleRoadSection, false),
                        buildSegment(5, inaccessibleRoadSection, false)));

        assertThat(accessibilityDestination.accessibleRoadSections())
                .containsExactlyInAnyOrder(accessibleRoadSection, partiallyAccessibleRoadSection);
        assertThat(accessibilityDestination.inaccessibleRoadSections()).containsExactly(inaccessibleRoadSection);
    }

    private static DirectionalSegment buildSegment(int id, RoadSection roadSection, boolean accessible) {
        return DirectionalSegment.builder()
                .id(id)
                .accessible(accessible)
                .roadSectionFragment(RoadSectionFragment.builder().id(id * 100).roadSection(roadSection).build())
                .build();
    }
}
