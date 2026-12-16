package nu.ndw.nls.accessibilitymap.job.trafficsign.cache;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.TrafficSign;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.TrafficSignType;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.TransportRestrictions;
import nu.ndw.nls.accessibilitymap.job.trafficsign.cache.mapper.DirectionMapper;
import nu.ndw.nls.accessibilitymap.job.trafficsign.cache.mapper.SupplementaryTrafficSignMapper;
import nu.ndw.nls.accessibilitymap.job.trafficsign.cache.mapper.TransportRestrictionMapper;
import nu.ndw.nls.accessibilitymap.job.trafficsign.cache.mapper.ZoneCodeTypeMapper;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ConditionsV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.FeatureV5Json;
import nu.ndw.nls.geometry.distance.FractionAndDistanceCalculator;
import org.locationtech.jts.geom.LineString;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrafficSignBuilder {

    private final FractionAndDistanceCalculator fractionAndDistanceCalculator;

    private final ZoneCodeTypeMapper zoneCodeTypeMapper;

    private final DirectionMapper directionMapper;

    private final TransportRestrictionMapper transportRestrictionMapper;

    private final SupplementaryTrafficSignMapper supplementaryTrafficSignMapper;

    private final Validator validator;

    public Optional<TrafficSign> mapFromTrafficSignGeoJsonDto(
            LineString nwbRoadSectionGeometry,
            FeatureV5Json featureV5Json,
            AtomicInteger idSequenceSupplier) {

        try {
            if (Objects.isNull(nwbRoadSectionGeometry)) {
                throw new IllegalStateException("Traffic sign with id '%s' is missing a road section."
                        .formatted(featureV5Json.getId()));
            }

            Double fraction = featureV5Json.getProperties().getFraction();
            if (Objects.isNull(fraction)) {
                throw new IllegalStateException("Traffic sign with id '%s' is missing a fraction."
                        .formatted(featureV5Json.getId()));
            }

            if (Objects.isNull(featureV5Json.getProperties().getRoadSectionId())) {
                throw new IllegalStateException("Traffic sign with id '%s' is missing a roadSectionId."
                        .formatted(featureV5Json.getId()));
            }

            var coordinateAndBearing = fractionAndDistanceCalculator.getCoordinateAndBearing(nwbRoadSectionGeometry, fraction);

            TrafficSignType trafficSignType = TrafficSignType.fromRvvCode(featureV5Json.getProperties().getRvvCode());
            TrafficSign trafficSign = TrafficSign.builder()
                    .id(idSequenceSupplier.getAndIncrement())
                    .externalId(featureV5Json.getId().toString())
                    .roadSectionId(featureV5Json.getProperties().getRoadSectionId())
                    .trafficSignType(trafficSignType)
                    .direction(directionMapper.map(featureV5Json.getProperties().getDrivingDirection()))
                    .fraction(fraction)
                    //In GeoJSON, a Point's coordinates are always [longitude, latitude] (X, Y),
                    .latitude(featureV5Json.getGeometry().getCoordinates().getLast().doubleValue())
                    .longitude(featureV5Json.getGeometry().getCoordinates().getFirst().doubleValue())
                    .zoneCodeType(zoneCodeTypeMapper.map(featureV5Json.getProperties().getZoneCode()))
                    .trafficRegulationOrderId(featureV5Json.getProperties().getTrafficOrderId())
                    .networkSnappedLatitude(coordinateAndBearing.coordinate().getY())
                    .networkSnappedLongitude(coordinateAndBearing.coordinate().getX())
                    .supplementaryTrafficSigns(featureV5Json.getProperties().getSupplementarySigns()
                            .stream()
                            .map(supplementaryTrafficSignMapper::map)
                            .toList())
                    .build();

            ConditionsV5Json conditions = featureV5Json.getProperties().getConditions();

            TransportRestrictions transportRestrictions = transportRestrictionMapper.map(
                    conditions,
                    featureV5Json.getProperties().getTrafficOrderId());

            TrafficSign trafficSignResult = trafficSign.withTransportRestrictions(transportRestrictions);

            validate(trafficSignResult);

            return Optional.of(trafficSignResult);
        } catch (RuntimeException exception) {
            log.debug(
                    "Traffic sign with id '{}' is incomplete and will be skipped. Traffic sign: {}",
                    featureV5Json.getId(), featureV5Json, exception);
            return Optional.empty();
        }
    }

    private void validate(TrafficSign trafficSign) {
        Set<ConstraintViolation<TrafficSign>> constraintViolations = validator.validate(trafficSign);
        if (!constraintViolations.isEmpty()) {
            throw new ConstraintViolationException(constraintViolations);
        }
    }
}
