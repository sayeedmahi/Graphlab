package com.graphlab.model;

import com.graphlab.util.InvalidInputException;
import java.util.ArrayList;
import java.util.List;

/*
 Represents a directed/undirected weighted graph with 1-indexed nodes.
 */
public class Graph {
    private final int nodeCount;
    private final boolean directed;
    private final List<Edge> edges=new ArrayList<>();
    private final List<List<Edge>> adjacency=new ArrayList<>();
    public Graph(int nodeCount, boolean directed) {
        this.nodeCount=nodeCount;
        this.directed=directed;
        for (int i=0; i<=nodeCount; i++) {
            adjacency.add(new ArrayList<>());
        }
    }
    public void addEdge(int from, int to, int weight) throws InvalidInputException {
        if (from<1 || from>nodeCount || to<1 || to>nodeCount) {
            throw new InvalidInputException("Node numbers must be between 1 and " + nodeCount + ".");
        }
        Edge edge=new Edge(from, to, weight);
        edges.add(edge);
        adjacency.get(from).add(edge);
        if (!directed) {
            adjacency.get(to).add(new Edge(to, from, weight));
        }
    }
    public int getNodeCount() {
        return nodeCount;
    }
    public boolean isDirected() {
        return directed;
    }
    public List<Edge> getEdges() {
        return edges;
    }
    public List<Edge> getNeighbors(int node) {
        return adjacency.get(node);
    }
    public int getEdgeIndex(int fromNode, int toNode) {
        for (int index=0; index < edges.size(); index++) {
            Edge edge=edges.get(index);
            if (edge.getFrom()==fromNode && edge.getTo()==toNode) {
                return index;
            }
            if (!directed && edge.getFrom()==toNode && edge.getTo()==fromNode) {
                return index;
            }
        }
        return -1;
    }
}