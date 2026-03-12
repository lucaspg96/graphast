package br.ufc.insightlab.graphast.structure;

import br.ufc.insightlab.graphast.model.Edge;
import br.ufc.insightlab.graphast.model.Node;
import org.junit.Before;
import org.junit.Test;

import java.util.Iterator;

import static org.junit.Assert.*;

public class DefaultGraphStructureTest {

    private DefaultGraphStructure s;

    @Before
    public void setUp() {
        s = new DefaultGraphStructure();
    }

    // -----------------------------------------------------------------------
    // L3: allNodesIterator / allEdgesIterator must skip soft-deleted entries
    // -----------------------------------------------------------------------

    @Test
    public void testAllNodesIteratorSkipsSoftDeleted() {
        Node n0 = new Node(0), n1 = new Node(1);
        s.addNode(n0);
        s.addNode(n1);
        s.removeNode(n0);

        Iterator<Node> it = s.allNodesIterator();
        assertTrue("Should have one remaining node", it.hasNext());
        assertEquals("Remaining node should be n1", n1, it.next());
        assertFalse("Should have no more nodes", it.hasNext());
    }

    @Test
    public void testAllEdgesIteratorSkipsSoftDeleted() {
        Node n0 = new Node(0), n1 = new Node(1), n2 = new Node(2);
        s.addNode(n0);
        s.addNode(n1);
        s.addNode(n2);
        Edge e01 = new Edge(0, 1);
        Edge e02 = new Edge(0, 2);
        s.addEdge(e01);
        s.addEdge(e02);
        s.removeEdge(e01);

        Iterator<Edge> it = s.allEdgesIterator();
        assertTrue("Should have one remaining edge", it.hasNext());
        assertEquals("Remaining edge should be e02", e02, it.next());
        assertFalse("Should have no more edges", it.hasNext());
    }

    @Test
    public void testAllNodesIteratorEmptyAfterAllRemoved() {
        Node n0 = new Node(0);
        s.addNode(n0);
        s.removeNode(n0);

        assertFalse("Iterator should be empty after all nodes removed",
                s.allNodesIterator().hasNext());
    }

    @Test
    public void testAllEdgesIteratorEmptyAfterAllRemoved() {
        Node n0 = new Node(0), n1 = new Node(1);
        s.addNode(n0);
        s.addNode(n1);
        Edge e = new Edge(0, 1);
        s.addEdge(e);
        s.removeEdge(e);

        assertFalse("Iterator should be empty after all edges removed",
                s.allEdgesIterator().hasNext());
    }

    // -----------------------------------------------------------------------
    // L4: removed slots must be recycled on re-add
    // -----------------------------------------------------------------------

    @Test
    public void testNodeCountCorrectAfterRemoveAndReAdd() {
        Node n0 = new Node(0), n1 = new Node(1), n99 = new Node(99);
        s.addNode(n0);
        s.addNode(n1);
        assertEquals(2, s.getNumberOfNodes());

        s.removeNode(n0);
        assertEquals(1, s.getNumberOfNodes());

        s.addNode(n99);
        assertEquals(2, s.getNumberOfNodes());
        assertTrue("n99 must be reachable", s.containsNode(99));
    }

    @Test
    public void testEdgeCountCorrectAfterRemoveAndReAdd() {
        Node n0 = new Node(0), n1 = new Node(1), n2 = new Node(2);
        s.addNode(n0);
        s.addNode(n1);
        s.addNode(n2);
        Edge e01 = new Edge(0, 1);
        Edge e02 = new Edge(0, 2);
        s.addEdge(e01);
        assertEquals(1, s.getNumberOfEdges());

        s.removeEdge(e01);
        assertEquals(0, s.getNumberOfEdges());

        s.addEdge(e02);
        assertEquals(1, s.getNumberOfEdges());
        assertTrue("e02 must be reachable", s.containsEdge(e02.getId()));
    }

    @Test
    public void testRemovedNodeSlotIsRecycledOnReAdd() {
        // Add and immediately remove 50 nodes, then re-add 50 different nodes.
        // The internal ArrayList must not grow beyond 50 entries.
        for (int i = 0; i < 50; i++) {
            Node n = new Node(i);
            s.addNode(n);
            s.removeNode(n);
        }
        // Add 50 new distinct nodes reusing recycled slots
        for (int i = 100; i < 150; i++) {
            s.addNode(new Node(i));
        }
        assertEquals("numberOfNodes must equal 50", 50, s.getNumberOfNodes());
        for (int i = 100; i < 150; i++) {
            assertTrue("Node " + i + " must be present", s.containsNode(i));
        }
    }

    @Test
    public void testRemovedEdgeSlotIsRecycledOnReAdd() {
        Node n0 = new Node(0), n1 = new Node(1), n2 = new Node(2);
        s.addNode(n0);
        s.addNode(n1);
        s.addNode(n2);

        for (int trial = 0; trial < 20; trial++) {
            Edge e01 = new Edge(0, 1);
            s.addEdge(e01);
            s.removeEdge(e01);
        }
        Edge e02 = new Edge(0, 2);
        s.addEdge(e02);

        assertEquals(1, s.getNumberOfEdges());
        assertTrue("e02 must be in the structure", s.containsEdge(e02.getId()));
        Iterator<Edge> outEdges = s.getAllOutEdgesIterator(0);
        assertTrue("Node 0 must have exactly one out-edge", outEdges.hasNext());
        assertEquals("That out-edge must be e02", e02, outEdges.next());
        assertFalse("No further out-edges", outEdges.hasNext());
    }

    @Test
    public void testAdjacencyCleanedUpOnNodeRemoval() {
        Node n0 = new Node(0), n1 = new Node(1);
        s.addNode(n0);
        s.addNode(n1);
        Edge e = new Edge(0, 1);
        s.addEdge(e);

        s.removeNode(n0);

        // n1 must have no dangling in-edges from the removed edge
        assertFalse("n1 must have no in-edges after n0 was removed",
                s.getAllInEdgesIterator(1).hasNext());
    }

    @Test
    public void testAdjacencyCleanedUpOnEdgeRemoval() {
        Node n0 = new Node(0), n1 = new Node(1);
        s.addNode(n0);
        s.addNode(n1);
        Edge e = new Edge(0, 1);
        s.addEdge(e);

        s.removeEdge(e);

        assertFalse("n0 must have no out-edges after e removed",
                s.getAllOutEdgesIterator(0).hasNext());
        assertFalse("n1 must have no in-edges after e removed",
                s.getAllInEdgesIterator(1).hasNext());
    }

    @Test
    public void testRecycledEdgeSlotDoesNotCorruptAdjacency() {
        // The edge slot of a removed edge is reused for a completely different edge.
        // The old endpoint must NOT see the new edge in its adjacency list.
        Node n0 = new Node(0), n1 = new Node(1), n2 = new Node(2), n3 = new Node(3);
        s.addNode(n0);
        s.addNode(n1);
        s.addNode(n2);
        s.addNode(n3);

        Edge e01 = new Edge(0, 1);
        s.addEdge(e01);         // gets internal index X
        s.removeEdge(e01);      // index X goes back to the free list

        Edge e23 = new Edge(2, 3);
        s.addEdge(e23);         // should reuse index X

        // n1 must NOT see e23 in its adjacency (even though e23 reused index X)
        assertFalse("n1 must have no in-edges after slot reuse",
                s.getAllInEdgesIterator(1).hasNext());

        // n2 and n3 must see e23 correctly
        Iterator<Edge> out2 = s.getAllOutEdgesIterator(2);
        assertTrue("n2 must have an out-edge", out2.hasNext());
        assertEquals("n2's out-edge must be e23", e23, out2.next());

        Iterator<Edge> in3 = s.getAllInEdgesIterator(3);
        assertTrue("n3 must have an in-edge", in3.hasNext());
        assertEquals("n3's in-edge must be e23", e23, in3.next());
    }
}
