package nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign.mappers;

import nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign.dto.SupplementaryTrafficSign;
import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.SupplementarySignV5Json;
import org.springframework.stereotype.Component;

@Component
public class SupplementarySignV5JsonMapper {

    public SupplementarySignV5Json map(SupplementaryTrafficSign supplementaryTrafficSign) {
        if (supplementaryTrafficSign == null) {
            return null;
        }

        return SupplementarySignV5Json.builder()
                .text(supplementaryTrafficSign.text())
                .signCode(supplementaryTrafficSign.signType())
                .build();
    }
}
