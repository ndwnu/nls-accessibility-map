package nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign.mappers;

import java.util.Collection;
import java.util.List;
import nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign.dto.TrafficSignCondition;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ConditionPropertiesV5Json;
import org.springframework.stereotype.Component;

@Component
public class ConditionPropertiesV5JsonMapper {

    public ConditionPropertiesV5Json map(TrafficSignCondition trafficSignCondition) {
        if (trafficSignCondition == null) {
            return null;
        }

        return ConditionPropertiesV5Json.builder()
                .vehicleType(toList(trafficSignCondition.vehicleType()))
                .category(toList(trafficSignCondition.category()))
                .timeValidity(trafficSignCondition.timeValidity())
                .emissionClass(trafficSignCondition.emissionClass())
                .fuelType(trafficSignCondition.fuelType())
                .length(trafficSignCondition.lengthInM())
                .width(trafficSignCondition.widthInM())
                .height(trafficSignCondition.heightInM())
                .weight(trafficSignCondition.weightInTon())
                .axleWeight(trafficSignCondition.axleWeightInTon())
                .build();
    }

    private static <T> List<T> toList(Collection<T> values) {
        return values == null ? null : List.copyOf(values);
    }
}
