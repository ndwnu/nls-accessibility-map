package nu.ndw.nls.accessibilitymap.accessibility.graphhopper.util;

import static nu.ndw.nls.routingmapmatcher.network.model.Link.WAY_ID_KEY;

import com.graphhopper.routing.querygraph.QueryGraph;
import com.graphhopper.routing.util.EncodingManager;
import com.graphhopper.storage.index.Snap;
import com.graphhopper.util.EdgeExplorer;
import com.graphhopper.util.EdgeIterator;
import com.graphhopper.util.GHUtility;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class EdgeKeyResolver {

    /**
     * Finds the edge keys of the edges that arrive at the snap, i.e. the directions of travel that end at the snapped location. The query
     * graph cuts the road section at the snap, so the virtual node has an edge on each side. Edges iterated from the virtual node leave
     * it, so the arriving directions are the reverse of the iterated edge keys.
     */
    public List<Integer> findArrivingForSnap(Snap snap, QueryGraph queryGraph, EncodingManager encodingManager) {
        int targetRoadSectionId = snap.getClosestEdge().get(encodingManager.getIntEncodedValue(WAY_ID_KEY));

        List<Integer> arrivingEdgeKeys = new ArrayList<>();
        EdgeExplorer edgeExplorer = queryGraph.createEdgeExplorer();
        EdgeIterator edgeIterator = edgeExplorer.setBaseNode(snap.getClosestNode());
        while (edgeIterator.next()) {
            int edgeRoadSectionId = edgeIterator.get(encodingManager.getIntEncodedValue(WAY_ID_KEY));
            if (edgeRoadSectionId == targetRoadSectionId) {
                arrivingEdgeKeys.add(GHUtility.reverseEdgeKey(edgeIterator.getEdgeKey()));
            }
        }

        if (arrivingEdgeKeys.isEmpty()) {
            throw new IllegalStateException("A snap should always have an edge associated with a way id.");
        }
        return arrivingEdgeKeys;
    }
}
