package nu.ndw.nls.accessibilitymap.accessibility.service;

import com.graphhopper.routing.querygraph.QueryGraph;
import com.graphhopper.routing.weighting.Weighting;
import com.graphhopper.storage.index.Snap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.Location;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.SnapRestriction;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.Restriction;
import nu.ndw.nls.accessibilitymap.accessibility.core.dto.restriction.Restrictions;
import nu.ndw.nls.accessibilitymap.accessibility.graphhopper.algorithm.weight.WeightingFactory;
import nu.ndw.nls.accessibilitymap.accessibility.graphhopper.querygraph.QueryGraphConfigurer;
import nu.ndw.nls.accessibilitymap.accessibility.graphhopper.util.Snapper;
import nu.ndw.nls.accessibilitymap.accessibility.network.dto.NetworkData;
import nu.ndw.nls.accessibilitymap.accessibility.service.dto.AccessibilityNetwork;
import nu.ndw.nls.accessibilitymap.accessibility.service.exception.AccessibilityLocationNotFoundException;
import nu.ndw.nls.accessibilitymap.accessibility.speedlimit.dto.SpeedLimits;
import nu.ndw.nls.routingmapmatcher.network.NetworkGraphHopper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccessibilityNetworkProvider {

    private final QueryGraphConfigurer queryGraphConfigurer;

    private final Snapper snapper;

    public final WeightingFactory weightingFactory;

    public AccessibilityNetwork get(
            NetworkData networkData,
            Restrictions restrictions,
            SpeedLimits speedLimits,
            Location from,
            Location destination
    ) {

        Optional<Snap> fromSnap = snapper.snapLocation(networkData, from);
        if (fromSnap.isEmpty()) {
            throw new AccessibilityLocationNotFoundException(from);
        }
        Optional<Snap> destinationSnap = snapper.snapLocation(networkData, destination);
        if (Objects.nonNull(destination) && destinationSnap.isEmpty()) {
            throw new AccessibilityLocationNotFoundException(destination);
        }

        NetworkGraphHopper networkGraphHopper = networkData.getNetworkGraphHopper();
        List<SnapRestriction> snapRestrictions = restrictions.stream()
                .map(restriction -> snapper.snapRestriction(networkGraphHopper, restriction)
                        .map(snap -> new SnapRestriction(snap, restriction)).orElse(null))
                .filter(Objects::nonNull)
                .toList();

        List<Snap> snaps = Stream.of(
                        snapRestrictions.stream().map(SnapRestriction::snap),
                        Stream.of(fromSnap.get()),
                        destinationSnap.stream()
                )
                .flatMap(snapStream -> snapStream)
                .toList();

        QueryGraph queryGraph = QueryGraph.create(networkGraphHopper.getBaseGraph(), snaps);
        Map<Integer, List<Restriction>> restrictionsByEdgeKey = queryGraphConfigurer.createEdgeRestrictions(
                networkData.getNetworkGraphHopper().getEncodingManager(),
                queryGraph,
                snapRestrictions);

        Weighting weighting = weightingFactory.createWeighting(queryGraph, networkData, speedLimits);
        Weighting weightingOnlyCarAccessible = weightingFactory.createWeightingOnlyCarAccessible(queryGraph, networkData, speedLimits);
        return new AccessibilityNetwork(
                networkData,
                queryGraph,
                restrictions,
                restrictionsByEdgeKey,
                fromSnap.get(),
                destinationSnap.orElse(null),
                weighting,
                weightingOnlyCarAccessible);
    }
}
