package br.ufc.insightlab.graphast.serialization;

import br.ufc.insightlab.graphast.model.Edge;
import br.ufc.insightlab.graphast.model.Graph;
import br.ufc.insightlab.graphast.model.Node;
import br.ufc.insightlab.graphast.model.components.spatial_components.SpatialNodeComponent;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileNotFoundException;

import static org.junit.Assert.*;

public class JavaGraphSerializerTest {

    private static final String TEST_PATH = "target/test-graph-serializer";
    private JavaGraphSerializer serializer;
    private Graph graph;
    private Node n0, n1, n2;
    private Edge e01, e12;

    @Before
    public void setUp() {
        serializer = new JavaGraphSerializer();

        graph = new Graph();
        n0 = new Node(0);
        n1 = new Node(1);
        n2 = new Node(2);
        e01 = new Edge(0, 1);
        e12 = new Edge(1, 2);
        graph.addNodes(n0, n1, n2);
        graph.addEdges(e01, e12);
    }

    @After
    public void tearDown() {
        SerializationUtils.deleteSerializedGraph(TEST_PATH);
    }

    @Test
    public void testSaveCreatesFile() {
        serializer.save(TEST_PATH, graph);
        assertTrue("Serialized file must exist after save",
                new File(TEST_PATH + ".graphast").exists());
    }

    @Test
    public void testSaveAndLoadRoundTrip() throws FileNotFoundException {
        serializer.save(TEST_PATH, graph);
        Graph loaded = serializer.load(TEST_PATH);

        assertEquals("Number of nodes must be preserved", 3, loaded.getNumberOfNodes());
        assertEquals("Number of edges must be preserved", 2, loaded.getNumberOfEdges());

        assertTrue("Node 0 must be present", loaded.containsNode(0));
        assertTrue("Node 1 must be present", loaded.containsNode(1));
        assertTrue("Node 2 must be present", loaded.containsNode(2));

        assertNotNull("Edge 0->1 must be reachable", loaded.getEdge(e01.getId()));
        assertNotNull("Edge 1->2 must be reachable", loaded.getEdge(e12.getId()));
    }

    @Test
    public void testSaveAndLoadPreservesNodeData() throws FileNotFoundException {
        n0.putData("label", "origin");
        n1.putData("label", "middle");

        serializer.save(TEST_PATH, graph);
        Graph loaded = serializer.load(TEST_PATH);

        assertEquals("Node 0 data must be preserved",
                "origin", loaded.getNode(0).getData("label"));
        assertEquals("Node 1 data must be preserved",
                "middle", loaded.getNode(1).getData("label"));
    }

    @Test
    public void testSaveAndLoadPreservesNodeComponents() throws FileNotFoundException {
        n0.addComponent(new SpatialNodeComponent(10.0, 20.0));
        n1.addComponent(new SpatialNodeComponent(30.0, 40.0));

        serializer.save(TEST_PATH, graph);
        Graph loaded = serializer.load(TEST_PATH);

        SpatialNodeComponent c0 = loaded.getNode(0).getComponent(SpatialNodeComponent.class);
        SpatialNodeComponent c1 = loaded.getNode(1).getComponent(SpatialNodeComponent.class);

        assertNotNull("Node 0 must have SpatialNodeComponent", c0);
        assertEquals("Node 0 lat must be preserved", 10.0, c0.getLat(), 0.0);
        assertEquals("Node 0 lng must be preserved", 20.0, c0.getLng(), 0.0);

        assertNotNull("Node 1 must have SpatialNodeComponent", c1);
        assertEquals("Node 1 lat must be preserved", 30.0, c1.getLat(), 0.0);
    }

    @Test(expected = FileNotFoundException.class)
    public void testLoadNonExistentPathThrows() throws FileNotFoundException {
        serializer.load("target/does-not-exist");
    }

    @Test
    public void testDeleteSerializedGraph() {
        serializer.save(TEST_PATH, graph);
        assertTrue("File must exist before delete",
                new File(TEST_PATH + ".graphast").exists());

        boolean deleted = SerializationUtils.deleteSerializedGraph(TEST_PATH);
        assertTrue("deleteSerializedGraph must return true", deleted);
        assertFalse("File must not exist after delete",
                new File(TEST_PATH + ".graphast").exists());
    }

    @Test
    public void testLoadPreservesEdgeWeightAndDirection() throws FileNotFoundException {
        e01.setWeight(3.14);
        e01.setBidirectional(true);

        serializer.save(TEST_PATH, graph);
        Graph loaded = serializer.load(TEST_PATH);

        Edge loadedEdge = loaded.getEdge(e01.getId());
        assertNotNull(loadedEdge);
        assertEquals("Edge weight must be preserved", 3.14, loadedEdge.getWeight(), 0.0001);
        assertTrue("Edge bidirectionality must be preserved", loadedEdge.isBidirectional());
    }
}
