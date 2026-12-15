package nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility;

import static org.assertj.core.api.Assertions.assertThat;

import com.graphhopper.storage.index.Snap;
import java.util.List;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.Direction;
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
    void accessibleInAnyDirection_noDirectionalSegments() {
        AccessibilityDestination accessibilityDestination = new AccessibilityDestination(snap, List.of());

        assertThat(accessibilityDestination.accessibleInAnyDirection()).isFalse();
    }

    @Test
    void roadSection() {
        RoadSection roadSection = RoadSection.builder().id(10L).build();
        RoadSectionFragment roadSectionFragment = RoadSectionFragment.builder().id(100).roadSection(roadSection).build();

        AccessibilityDestination accessibilityDestination = new AccessibilityDestination(
                snap,
                List.of(
                        DirectionalSegment.builder()
                                .id(1)
                                .roadSectionFragment(roadSectionFragment)
                                .direction(Direction.FORWARD)
                                .build(),
                        DirectionalSegment.builder()
                                .id(2)
                                .roadSectionFragment(roadSectionFragment)
                                .direction(Direction.BACKWARD)
                                .build()));

        assertThat(accessibilityDestination.roadSection()).isSameAs(roadSection);
    }
}
