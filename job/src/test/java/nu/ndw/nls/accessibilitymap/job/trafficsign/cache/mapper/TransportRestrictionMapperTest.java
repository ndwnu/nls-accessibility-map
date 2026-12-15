package nu.ndw.nls.accessibilitymap.job.trafficsign.cache.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.emission.EmissionZone;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.TransportConditions;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.TransportRestrictions;
import nu.ndw.nls.accessibilitymap.job.trafficsign.cache.mapper.emission.EmissionZoneMapper;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ConditionPropertiesV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ConditionsV5Json;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransportRestrictionMapperTest {

    private static final String TRAFFIC_REGULATION_ORDER_ID = "traffic-regulation-order-id";

    @Mock
    private TransportConditionsMapper transportConditionsMapper;

    @Mock
    private EmissionZoneMapper emissionZoneMapper;

    @InjectMocks
    private TransportRestrictionMapper transportRestrictionMapper;

    @Mock
    private EmissionZone emissionZone;

    @Mock
    private ConditionPropertiesV5Json restrictionConditionPropertiesV5Json;

    @Mock
    private TransportConditions restrictionTransportConditions;

    @Mock
    private ConditionPropertiesV5Json exemptionConditionPropertiesV5JsonA;

    @Mock
    private ConditionPropertiesV5Json exemptionConditionPropertiesV5JsonB;

    @Mock
    private TransportConditions exemptionTransportConditionsA;

    @Mock
    private TransportConditions exemptionTransportConditionsB;

    @Test
    void map() {
        when(emissionZoneMapper.map(TRAFFIC_REGULATION_ORDER_ID)).thenReturn(emissionZone);
        when(transportConditionsMapper.map(restrictionConditionPropertiesV5Json)).thenReturn(restrictionTransportConditions);
        when(transportConditionsMapper.map(exemptionConditionPropertiesV5JsonA)).thenReturn(exemptionTransportConditionsA);
        when(transportConditionsMapper.map(exemptionConditionPropertiesV5JsonB)).thenReturn(exemptionTransportConditionsB);

        TransportRestrictions result = transportRestrictionMapper.map(
                ConditionsV5Json.builder()
                        .restrictions(restrictionConditionPropertiesV5Json)
                        .exemptions(List.of(exemptionConditionPropertiesV5JsonA, exemptionConditionPropertiesV5JsonB))
                        .build(), TRAFFIC_REGULATION_ORDER_ID);

        assertThat(result.restrictions()).isEqualTo(restrictionTransportConditions);
        assertThat(result.exemptions()).containsExactly(exemptionTransportConditionsA, exemptionTransportConditionsB);
        assertThat(result.emissionZone()).isEqualTo(emissionZone);
    }

    @Test
    void map_nullValues() {
        TransportRestrictions result = transportRestrictionMapper.map(ConditionsV5Json.builder().build(), null);

        assertThat(result.emissionZone()).isNull();
        assertThat(result.exemptions()).isEmpty();

        verifyNoInteractions(emissionZoneMapper);
    }

    @Test
    void map_emptyEmissionZoneString() {
        TransportRestrictions result = transportRestrictionMapper.map(ConditionsV5Json.builder().build(), "");

        assertThat(result.emissionZone()).isNull();
        verifyNoInteractions(emissionZoneMapper);
    }
}
