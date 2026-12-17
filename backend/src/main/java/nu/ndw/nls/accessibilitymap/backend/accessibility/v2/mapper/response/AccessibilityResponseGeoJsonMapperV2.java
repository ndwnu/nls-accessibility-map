package nu.ndw.nls.accessibilitymap.backend.accessibility.v2.mapper.response;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.DirectionalSegment;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.RoadSection;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility.Accessibility;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.accessibility.AccessibilityDestination;
import nu.ndw.nls.accessibilitymap.backend.openapi.model.v2.AccessibilityRequestJson;
import nu.ndw.nls.accessibilitymap.backend.openapi.model.v2.AccessibilityResponseGeoJsonJson;
import nu.ndw.nls.accessibilitymap.backend.openapi.model.v2.DestinationFeaturePropertiesJson;
import nu.ndw.nls.accessibilitymap.backend.openapi.model.v2.DirectionJson;
import nu.ndw.nls.accessibilitymap.backend.openapi.model.v2.FeatureJson;
import nu.ndw.nls.accessibilitymap.backend.openapi.model.v2.LocationJson;
import nu.ndw.nls.accessibilitymap.backend.openapi.model.v2.RoadSectionSegmentFeaturePropertiesJson;
import nu.ndw.nls.geojson.geometry.model.GeometryJson.TypeEnum;
import nu.ndw.nls.geojson.geometry.model.LineStringJson;
import nu.ndw.nls.geojson.geometry.model.PointJson;
import org.locationtech.jts.geom.LineString;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccessibilityResponseGeoJsonMapperV2 {

    private final AccessibilityReasonsJsonMapperV2 accessibilityReasonsJsonMapperV2;

    public AccessibilityResponseGeoJsonJson map(AccessibilityRequestJson accessibilityRequestJson, Accessibility accessibility) {
        AtomicInteger idGenerator = new AtomicInteger();
        Optional<FeatureJson> destinationFeature = mapDestinationFeature(accessibilityRequestJson, accessibility, idGenerator);
        Stream<FeatureJson> roadSectionFeatures = accessibility.combinedAccessibility().stream()
                .flatMap(roadSection -> mapToRoadSectionFeature(accessibilityRequestJson, roadSection, idGenerator));

        return AccessibilityResponseGeoJsonJson.builder()
                .type(AccessibilityResponseGeoJsonJson.TypeEnum.FEATURE_COLLECTION)
                .features(Stream.concat(destinationFeature.stream(), roadSectionFeatures).toList())
                .build();
    }

    private Optional<FeatureJson> mapDestinationFeature(
            AccessibilityRequestJson accessibilityRequestJson,
            Accessibility accessibility,
            AtomicInteger idGenerator) {
        LocationJson requestDestination = accessibilityRequestJson.getDestination();

        return accessibility.destination()
                .filter(_ -> requestDestination != null)
                .map(destination -> FeatureJson.builder()
                    .id(idGenerator.incrementAndGet())
                    .type(FeatureJson.TypeEnum.FEATURE)
                    .geometry(new PointJson(List.of(requestDestination.getLongitude(), requestDestination.getLatitude()), TypeEnum.POINT))
                    .properties(DestinationFeaturePropertiesJson.builder()
                            .roadSectionId(getRoadSectionId(destination))
                            .accessible(destination.accessibleInAnyDirection())
                            .reasons(accessibilityReasonsJsonMapperV2.map(accessibility.reasons()))
                            .build())
                    .build());
    }

    /**
     * A destination on a junction node connects to multiple road sections, but only one can be reported. Prefer an accessible one; the
     * lowest ID keeps the choice deterministic.
     */
    private static long getRoadSectionId(AccessibilityDestination destination) {
        Set<RoadSection> roadSections = destination.accessibleInAnyDirection()
                ? destination.accessibleRoadSections()
                : destination.inaccessibleRoadSections();

        return Collections.min(roadSections.stream().map(RoadSection::getId).toList());
    }

    private Stream<FeatureJson> mapToRoadSectionFeature(
            AccessibilityRequestJson accessibilityRequestJson,
            RoadSection roadSection,
            AtomicInteger idGenerator) {

        boolean includeAccessibleRoadSections = includeAccessibleRoadSections(accessibilityRequestJson);
        boolean includeInAccessibleRoadSections = isIncludeInAccessibleRoadSections(accessibilityRequestJson);

        return roadSection.getRoadSectionFragments().stream()
                .flatMap(roadSectionFragment -> roadSectionFragment.getSegments().stream())
                .filter(directionalSegment ->
                        (includeAccessibleRoadSections && isAccessible(accessibilityRequestJson, directionalSegment))
                        || (includeInAccessibleRoadSections && !isAccessible(accessibilityRequestJson, directionalSegment)))
                .map(directionalSegment -> FeatureJson.builder()
                        .id(idGenerator.incrementAndGet())
                        .type(FeatureJson.TypeEnum.FEATURE)
                        .geometry(mapLineString(directionalSegment.getLineString()))
                        .properties(RoadSectionSegmentFeaturePropertiesJson.builder()
                                .roadSectionId(roadSection.getId())
                                .functionalRoadClass(roadSection.getFunctionalRoadClass())
                                .accessible(isAccessible(accessibilityRequestJson, directionalSegment))
                                .direction(DirectionJson.valueOf(directionalSegment.getDirection().name().toUpperCase(Locale.ROOT)))
                                .delayInMilliSecondsBecauseOfRestrictions(directionalSegment.getDelayInMilliSecondsBecauseOfRestrictions())
                                .build())
                        .build());
    }

    private static boolean isIncludeInAccessibleRoadSections(AccessibilityRequestJson accessibilityRequestJson) {
        return Objects.isNull(accessibilityRequestJson.getIncludeInaccessibleRoadSections())
               || accessibilityRequestJson.getIncludeInaccessibleRoadSections();
    }

    private static boolean includeAccessibleRoadSections(AccessibilityRequestJson accessibilityRequestJson) {
        return Objects.isNull(accessibilityRequestJson.getIncludeAccessibleRoadSections())
               || accessibilityRequestJson.getIncludeAccessibleRoadSections();
    }

    private static LineStringJson mapLineString(LineString lineString) {
        List<List<Double>> coordinates = Arrays.stream(lineString.getCoordinates())
                .map(coordinate -> List.of(coordinate.getX(), coordinate.getY()))
                .toList();

        return new LineStringJson(coordinates, TypeEnum.LINE_STRING);
    }

    public static boolean isAccessible(AccessibilityRequestJson accessibilityRequestJson, DirectionalSegment directionalSegment) {
        if (Objects.isNull(accessibilityRequestJson.getEffectivelyAccessible())
            || Boolean.FALSE.equals(accessibilityRequestJson.getEffectivelyAccessible())) {
            return directionalSegment.isAccessible();
        } else {
            return directionalSegment.getRoadSectionFragment().isAccessibleFromAnySegment();
        }
    }
}
