package nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign.dto.SupplementaryTrafficSign;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign.dto.TrafficSign;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign.dto.TrafficSignCondition;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign.mappers.ConditionPropertiesV5JsonMapper;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign.mappers.SupplementarySignV5JsonMapper;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ConditionPropertiesV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ConditionsV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.FeatureV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.GeometryJson;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.GeometryJson.TypeEnum;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.MainSignV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.SupplementarySignV5Json;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TrafficSignTestDataService {

    private final ConditionPropertiesV5JsonMapper conditionPropertiesV5JsonMapper;

    private final SupplementarySignV5JsonMapper supplementarySignV5JsonMapper;

    @SuppressWarnings("java:S109")
    public FeatureV5Json createTrafficSignGeoJsonDto(TrafficSign trafficSign) {
        return FeatureV5Json.builder()
                .id(UUID.fromString(trafficSign.id()))
                .geometry(GeometryJson.builder()
                        .type(TypeEnum.POINT)
                        .coordinates(List.of(BigDecimal.valueOf(trafficSign.location().x), BigDecimal.valueOf(trafficSign.location().y)))
                        .build())
                .properties(MainSignV5Json.builder()
                        .fraction(trafficSign.fraction())
                        .rvvCode(trafficSign.rvvCode())
                        .drivingDirection(trafficSign.directionType())
                        .roadSectionId(Math.toIntExact(trafficSign.roadSectionId()))
                        .trafficOrderId(trafficSign.regulationOrderId())
                        .supplementarySigns(mapTextSignDto(trafficSign.supplementaryTrafficSigns()))
                        .conditions(ConditionsV5Json.builder()
                                .restrictions(conditionPropertiesV5JsonMapper.map(trafficSign.restrictions()))
                                .exemptions(mapTrafficSignConditions(trafficSign.exemptions()))
                                .build())
                        .build())
                .build();
    }

    private List<ConditionPropertiesV5Json> mapTrafficSignConditions(List<TrafficSignCondition> trafficSignConditions) {
        if (trafficSignConditions == null) {
            return Collections.emptyList();
        }

        return trafficSignConditions
                .stream()
                .map(conditionPropertiesV5JsonMapper::map)
                .toList();
    }

    private List<SupplementarySignV5Json> mapTextSignDto(List<SupplementaryTrafficSign> supplementaryTrafficSigns) {
        if (supplementaryTrafficSigns == null) {
            return Collections.emptyList();
        }

        return supplementaryTrafficSigns
                .stream()
                .map(supplementarySignV5JsonMapper::map)
                .toList();
    }

}
