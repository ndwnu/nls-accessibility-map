package nu.ndw.nls.accessibilitymap.test.acceptance.driver.trafficsign.dto;

import nu.ndw.nls.accessibilitymap.trafficsignclient.feign.generated.model.v1.ObCodeJson;

public record SupplementaryTrafficSign(String name, ObCodeJson signType, String text) {
}
