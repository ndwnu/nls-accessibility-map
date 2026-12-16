package nu.ndw.nls.accessibilitymap.job.trafficsign.cache.mapper;

import nu.ndw.nls.accessibilitymap.accessibility.core.dto.Direction;
import org.springframework.stereotype.Component;

@Component
public class DirectionMapper {

    public Direction map(String drivingDirection) {
        if (drivingDirection == null) {
            return null;
        }

        return switch (drivingDirection) {
            case "FORTH" -> Direction.FORWARD;
            case "BACK" -> Direction.BACKWARD;
            default -> throw new IllegalStateException("Unexpected value: " + drivingDirection);
        };
    }
}
