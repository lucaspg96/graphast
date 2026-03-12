/*
 * MIT License
 *
 * Copyright (c) 2017 Insight Data Science Lab
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
*/

package br.ufc.insightlab.graphast.serialization;

import br.ufc.insightlab.graphast.model.Edge;
import br.ufc.insightlab.graphast.model.Graph;
import br.ufc.insightlab.graphast.model.Node;
import br.ufc.insightlab.graphast.structure.GraphStructure;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Serializes and deserializes a Graph using Java's built-in object serialization.
 *
 * <p>The format is a single {@code <path>.graphast} file that stores all alive nodes
 * (with their NodeComponents and data maps) followed by all alive edges (with their
 * EdgeComponents and data maps). GraphComponents are not persisted.</p>
 */
public class JavaGraphSerializer extends GraphSerializer {

    private static final String EXTENSION = ".graphast";

    /**
     * Saves all alive nodes and edges of the graph to {@code <path>.graphast}.
     *
     * @param path destination path (without extension).
     * @param graph the graph to save.
     * @throws RuntimeException if an I/O error occurs.
     */
    @Override
    public void save(String path, Graph graph) {
        String filePath = path + EXTENSION;
        File file = new File(filePath);
        if (file.getParentFile() != null)
            file.getParentFile().mkdirs();

        List<Node> nodes = new ArrayList<>();
        for (Node n : graph.getNodes()) nodes.add(n);

        List<Edge> edges = new ArrayList<>();
        for (Edge e : graph.getEdges()) edges.add(e);

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(nodes);
            oos.writeObject(edges);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save graph to " + filePath, e);
        }
    }

    /**
     * Loads a graph from {@code <path>.graphast} using the given structure.
     *
     * @param path source path (without extension).
     * @param structure the GraphStructure to use for the loaded graph.
     * @return the reconstructed Graph.
     * @throws FileNotFoundException if the file does not exist.
     * @throws RuntimeException if an I/O or deserialization error occurs.
     */
    @Override
    @SuppressWarnings("unchecked")
    public Graph load(String path, GraphStructure structure) throws FileNotFoundException {
        String filePath = path + EXTENSION;
        File file = new File(filePath);
        if (!file.exists())
            throw new FileNotFoundException(filePath);

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<Node> nodes = (List<Node>) ois.readObject();
            List<Edge> edges = (List<Edge>) ois.readObject();

            Graph g = new Graph(structure);
            for (Node n : nodes) g.addNode(n);
            for (Edge e : edges) g.addEdge(e);
            return g;
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load graph from " + filePath, e);
        }
    }

}
