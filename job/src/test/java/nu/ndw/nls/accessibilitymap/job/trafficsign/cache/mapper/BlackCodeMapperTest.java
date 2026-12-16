package nu.ndw.nls.accessibilitymap.job.trafficsign.cache.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import ch.qos.logback.classic.Level;
import java.util.UUID;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.trafficsign.TrafficSignType;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.FeatureV5Json;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.MainSignV5Json;
import nu.ndw.nls.springboot.test.logging.LoggerExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.EnumSource.Mode;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BlackCodeMapperTest {

    private BlackCodeMapper blackCodeMapper;

    private FeatureV5Json featureV5Json;

    @RegisterExtension
    LoggerExtension loggerExtension = new LoggerExtension();

    @BeforeEach
    void setUp() {
        featureV5Json = FeatureV5Json.builder()
                .id(UUID.randomUUID())
                .properties(MainSignV5Json.builder()
                        .roadSectionId(123)
                        .rvvCode(TrafficSignType.C1.getRvvCode())
                        .build())
                .build();

        blackCodeMapper = new BlackCodeMapper();
    }

    @Test
    void map() {
        featureV5Json.getProperties().setBlackCode("4.1");

        assertThat(blackCodeMapper.map(featureV5Json, TrafficSignType.C1)).isEqualTo(4.1d);
    }

    @Test
    void map_invalidValue() {
        featureV5Json.getProperties().setBlackCode("4.1s");

        assertThat(blackCodeMapper.map(featureV5Json, TrafficSignType.C1)).isNull();

        loggerExtension.containsLog(
                Level.WARN,
                "Unprocessable value %s for traffic sign with id %s and RVV code %s on road section %s".formatted(
                        featureV5Json.getProperties().getBlackCode(),
                        featureV5Json.getId(),
                        featureV5Json.getProperties().getRvvCode(),
                        featureV5Json.getProperties().getRoadSectionId()),
                "For input string: \"%s\"".formatted(featureV5Json.getProperties().getBlackCode()));
    }

    @ParameterizedTest
    @EmptySource
    @NullSource
    void map_emptyValue(String blackCode) {
        featureV5Json.getProperties().setBlackCode(blackCode);

        assertThat(blackCodeMapper.map(featureV5Json, TrafficSignType.C1)).isNull();
    }

    @ParameterizedTest
    @EnumSource(value = TrafficSignType.class, mode = Mode.INCLUDE, names = {"C17", "C18", "C19", "C20", "C21"})
    void map_blackCodeRequiredForTrafficSign(TrafficSignType trafficSignType) {
        featureV5Json.getProperties().setRvvCode(trafficSignType.getRvvCode());
        featureV5Json.getProperties().setBlackCode(null);

        assertThat(catchThrowable(() -> blackCodeMapper.map(featureV5Json, trafficSignType)))
                .hasMessage("Traffic sign with id '%s' is not containing a black code but that is required for type '%s'".formatted(
                        featureV5Json.getId(), trafficSignType))
                .isInstanceOf(IllegalStateException.class);
    }

    @ParameterizedTest
    @EnumSource(value = TrafficSignType.class, mode = Mode.EXCLUDE, names = {"C17", "C18", "C19", "C20", "C21"})
    void map_blackCodeNotRequiredForTrafficSign(TrafficSignType trafficSignType) {
        featureV5Json.getProperties().setRvvCode(trafficSignType.getRvvCode());
        featureV5Json.getProperties().setBlackCode("4.1s");

        assertThat(blackCodeMapper.map(featureV5Json, trafficSignType)).isNull();
    }
}
