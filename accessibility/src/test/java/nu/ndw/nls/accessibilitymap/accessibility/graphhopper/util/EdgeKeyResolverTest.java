package nu.ndw.nls.accessibilitymap.accessibility.graphhopper.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.when;

import com.graphhopper.routing.querygraph.QueryGraph;
import com.graphhopper.storage.index.Snap;
import com.graphhopper.util.EdgeExplorer;
import com.graphhopper.util.EdgeIterator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EdgeKeyResolverTest {

    private static final int CLOSEST_NODE = 1;

    @Mock
    private QueryGraph queryGraph;

    @Mock
    private EdgeExplorer edgeExplorer;

    @Mock
    private EdgeIterator edgeIterator;

    @Mock
    private Snap snap;

    private EdgeKeyResolver edgeKeyResolver;

    @BeforeEach
    void setUp() {
        edgeKeyResolver = new EdgeKeyResolver();

        when(queryGraph.createEdgeExplorer()).thenReturn(edgeExplorer);
        when(edgeExplorer.setBaseNode(CLOSEST_NODE)).thenReturn(edgeIterator);
        when(snap.getClosestNode()).thenReturn(CLOSEST_NODE);
    }

    @Test
    void findAllForSnap_ok_virtualNode() {
        when(edgeIterator.next())
                .thenReturn(true)
                .thenReturn(true)
                .thenReturn(false);
        // Edges iterated from the node leave it, so the opposite directions are the reversed keys (key ^ 1).
        when(edgeIterator.getEdgeKey()).thenReturn(14, 17);

        assertThat(edgeKeyResolver.findAllForSnap(snap, queryGraph)).containsExactly(14, 15, 17, 16);
    }

    @Test
    void findAllForSnap_ok_snapOnExistingNodeWhereMultipleRoadSectionsMeet() {
        when(edgeIterator.next())
                .thenReturn(true)
                .thenReturn(true)
                .thenReturn(false);
        when(edgeIterator.getEdgeKey()).thenReturn(14, 21);

        assertThat(edgeKeyResolver.findAllForSnap(snap, queryGraph)).containsExactly(14, 15, 21, 20);
    }

    @Test
    void findAllForSnap_ok_singleEdge() {
        when(edgeIterator.next())
                .thenReturn(true)
                .thenReturn(false);
        when(edgeIterator.getEdgeKey()).thenReturn(14);

        assertThat(edgeKeyResolver.findAllForSnap(snap, queryGraph)).containsExactly(14, 15);
    }

    @Test
    void findAllForSnap_exception_noEdgesConnectedToSnap() {
        when(edgeIterator.next()).thenReturn(false);

        assertThatIllegalStateException()
                .isThrownBy(() -> edgeKeyResolver.findAllForSnap(snap, queryGraph))
                .withMessage("A snap should always have at least one edge connected to its closest node.");
    }
}
