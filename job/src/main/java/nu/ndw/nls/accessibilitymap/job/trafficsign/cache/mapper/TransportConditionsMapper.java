package nu.ndw.nls.accessibilitymap.job.trafficsign.cache.mapper;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.TransportType;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.Category;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.TransportConditions;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.value.Maximum;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ConditionPropertiesV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ConditionPropertiesV5Json.CategoryEnum;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ConditionPropertiesV5Json.VehicleTypeEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransportConditionsMapper {

    private static final int MULTIPLIER_FROM_METERS_TO_CM = 100;

    private static final int MULTIPLIER_FROM_TONNE_TO_KILO_GRAM = 1000;

    private final VehicleTypeToTransportTypeMapper vehicleTypeToTransportTypeMapper;

    private final CategoryMapper categoryMapper;

    private final EuroClassificationMapper euroClassificationMapper;

    private final FuelTypeMapper fuelTypeMapper;

    public TransportConditions map(ConditionPropertiesV5Json conditionPropertiesDtoV5Json) {
        if (conditionPropertiesDtoV5Json == null) {
            return TransportConditions.unrestricted();
        }

        return TransportConditions.builder()
                .transportTypes(mapToTransportType(conditionPropertiesDtoV5Json.getVehicleType()))
                .categories(mapToCategories(conditionPropertiesDtoV5Json.getCategory()))
                .timeValidity(conditionPropertiesDtoV5Json.getTimeValidity())
                .emissionClass(euroClassificationMapper.map(conditionPropertiesDtoV5Json.getEmissionClass()))
                .fuelType(fuelTypeMapper.map(conditionPropertiesDtoV5Json.getFuelType()))
                .vehicleAxleLoadInKg(mapMaximum(conditionPropertiesDtoV5Json.getAxleWeight(), MULTIPLIER_FROM_TONNE_TO_KILO_GRAM))
                .vehicleWeightInKg(mapMaximum(conditionPropertiesDtoV5Json.getWeight(), MULTIPLIER_FROM_TONNE_TO_KILO_GRAM))
                .vehicleHeightInCm(mapMaximum(conditionPropertiesDtoV5Json.getHeight(), MULTIPLIER_FROM_METERS_TO_CM))
                .vehicleLengthInCm(mapMaximum(conditionPropertiesDtoV5Json.getLength(), MULTIPLIER_FROM_METERS_TO_CM))
                .vehicleWidthInCm(mapMaximum(conditionPropertiesDtoV5Json.getWidth(), MULTIPLIER_FROM_METERS_TO_CM))
                .build();
    }

    private Set<TransportType> mapToTransportType(List<VehicleTypeEnum> vehicleTypeEnums) {
        if (CollectionUtils.isEmpty(vehicleTypeEnums)) {
            return Collections.emptySet();
        }

        return vehicleTypeEnums
                .stream()
                .map(vehicleTypeToTransportTypeMapper::map)
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
    }

    private Set<Category> mapToCategories(List<CategoryEnum> categoryEnums) {
        if (CollectionUtils.isEmpty(categoryEnums)) {
            return Collections.emptySet();
        }

        return categoryEnums.stream()
                .map(categoryMapper::map)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private static Maximum mapMaximum(Double maximum, int multiplier) {
        if (maximum == null) {
            return null;
        }

        return Maximum.builder().value(maximum * multiplier).build();
    }
}
