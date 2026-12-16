package nu.ndw.nls.accessibilitymap.job.trafficsign.cache.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.SupplementarySignType;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.SupplementaryTrafficSign;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ObCodeJson;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.SupplementarySignV5Json;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SupplementaryTrafficSignMapperTest {

    private static final String TEXT = "text";

    @Mock
    private SupplementaryTrafficSignTypeMapper supplementaryTrafficSignTypeMapper;

    @InjectMocks
    private SupplementaryTrafficSignMapper supplementaryTrafficSignMapper;

    @Mock
    private ObCodeJson obCode;

    @Mock
    private SupplementarySignType supplementarySignType;

    @Test
    void map() {
        when(supplementaryTrafficSignTypeMapper.map(obCode)).thenReturn(supplementarySignType);

        SupplementaryTrafficSign trafficSignMappingResult = supplementaryTrafficSignMapper.map(SupplementarySignV5Json.builder()
                .text(TEXT)
                .signCode(obCode)
                .build());

        assertThat(trafficSignMappingResult.text()).isEqualTo(TEXT);
        assertThat(trafficSignMappingResult.type()).isEqualTo(supplementarySignType);
    }
}
