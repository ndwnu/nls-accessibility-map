package nu.ndw.nls.accessibilitymap.accessibility.core.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RoadSectionFragmentTest {

    @Mock
    private DirectionalSegment forwardSegment;

    @Mock
    private DirectionalSegment backwardSegment;

    @ParameterizedTest
    @CsvSource(textBlock = """
            true, true, true
            false, false, false
            true, false, true
            false, true, true
            """)
    void isAccessibleFromAnySegment(boolean forwardsAccessible, boolean backwardsAccessible, boolean expectedAccessibility) {
        RoadSectionFragment roadSectionFragment = RoadSectionFragment.builder()
                .forwardSegment(forwardSegment)
                .backwardSegment(backwardSegment)
                .build();

        when(forwardSegment.isAccessible()).thenReturn(forwardsAccessible);
        lenient().when(backwardSegment.isAccessible()).thenReturn(backwardsAccessible);

        assertThat(roadSectionFragment.isAccessibleFromAnySegment()).isEqualTo(expectedAccessibility);
    }

    @Test
    void getSegments() {
        RoadSectionFragment roadSectionFragment = RoadSectionFragment.builder()
                .forwardSegment(forwardSegment)
                .backwardSegment(backwardSegment)
                .build();

        assertThat(roadSectionFragment.getSegments()).containsExactly(forwardSegment, backwardSegment);
    }

    @Test
    void getSegments_noBackSegment() {
        RoadSectionFragment roadSectionFragment = RoadSectionFragment.builder()
                .forwardSegment(forwardSegment)
                .build();

        assertThat(roadSectionFragment.getSegments()).containsExactly(forwardSegment);
    }

    @ParameterizedTest
    @CsvSource(textBlock = """
            true, true, true
            true, false, false
            false, true, false
            false, false, false
            """)
    void isAccessibleFromAllSegments(boolean forwardAccessible, boolean backwardAccessible, boolean result) {
        when(forwardSegment.isAccessible()).thenReturn(forwardAccessible);
        if (forwardAccessible) {
            when(backwardSegment.isAccessible()).thenReturn(backwardAccessible);
        }

        RoadSectionFragment roadSectionFragment = RoadSectionFragment.builder()
                .forwardSegment(forwardSegment)
                .backwardSegment(backwardSegment)
                .build();

        assertThat(roadSectionFragment.isAccessibleFromAllSegments()).isEqualTo(result);
    }

    @ParameterizedTest
    @CsvSource(textBlock = """
            true, true, false
            true, false, false
            false, true, false
            false, false, true
            """)
    void isNotAccessibleFromAllSegments(boolean forwardAccessible, boolean backwardAccessible, boolean result) {
        when(forwardSegment.isAccessible()).thenReturn(forwardAccessible);
        if (!forwardAccessible) {
            when(backwardSegment.isAccessible()).thenReturn(backwardAccessible);
        }

        RoadSectionFragment roadSectionFragment = RoadSectionFragment.builder()
                .forwardSegment(forwardSegment)
                .backwardSegment(backwardSegment)
                .build();

        assertThat(roadSectionFragment.isNotAccessibleFromAllSegments()).isEqualTo(result);
    }

    @ParameterizedTest
    @CsvSource(textBlock = """
            true, true, false
            true, false, true
            false, true, true
            false, false, false
            """)
    void isPartiallyAccessible(boolean forwardAccessible, boolean backwardAccessible, boolean result) {
        when(forwardSegment.isAccessible()).thenReturn(forwardAccessible);
        when(backwardSegment.isAccessible()).thenReturn(backwardAccessible);

        RoadSectionFragment roadSectionFragment = RoadSectionFragment.builder()
                .forwardSegment(forwardSegment)
                .backwardSegment(backwardSegment)
                .build();

        assertThat(roadSectionFragment.isPartiallyAccessible()).isEqualTo(result);
    }
}
