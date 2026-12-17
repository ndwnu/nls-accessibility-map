package nu.ndw.nls.accessibilitymap.accessibility.graphhopper.util;

import com.graphhopper.routing.querygraph.QueryGraph;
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
     * Finds the edge keys, in both directions of travel, of all edges connected to the closest node of the snap. This is the virtual node
     * if the query graph cut a road section at the snap, in which case these are the two halves of that road section. If the snap is on an
     * existing node, these are the edges of all road sections that meet at that node. Edges iterated from the node always leave it, so the
     * opposite direction is the reversed key (key ^ 1). Not every returned key has a segment: only directions that can be traversed do.
     */
    public List<Integer> findAllForSnap(Snap snap, QueryGraph queryGraph) {
        List<Integer> edgeKeys = new ArrayList<>();
        EdgeExplorer edgeExplorer = queryGraph.createEdgeExplorer();
        EdgeIterator edgeIterator = edgeExplorer.setBaseNode(snap.getClosestNode());
        while (edgeIterator.next()) {
            int edgeKey = edgeIterator.getEdgeKey();
            edgeKeys.add(edgeKey);
            edgeKeys.add(GHUtility.reverseEdgeKey(edgeKey));
        }

        if (edgeKeys.isEmpty()) {
            throw new IllegalStateException("A snap should always have at least one edge connected to its closest node.");
        }
        return edgeKeys;
    }
}
