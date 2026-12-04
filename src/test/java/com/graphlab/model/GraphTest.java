package com.graphlab.model;

import com.graphlab.util.InvalidInputException;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphTest {

    @Test
    void directedGraphAddsEdgeInOneDirectionOnly() throws InvalidInputException {
        Graph graph = new Graph(3, true);
        graph.addEdge(1, 2, 5);

        assertEquals(3, graph.getNodeCount());
        assertTrue(graph.isDirected());
        assertEquals(1, graph.getEdges().size());

        List<Edge> fromNode1 = graph.getNeighbors(1);
        assertEquals(1, fromNode1.size());
        assertEquals(2, fromNode1.get(0).getTo());
        assertEquals(5, fromNode1.get(0).getWeight());

        assertTrue(graph.getNeighbors(2).isEmpty());
    }

    @Test
    void undirectedGraphAddsReverseNeighborWithoutDuplicatingEdgeList() throws InvalidInputException {
        Graph graph = new Graph(3, false);
        graph.addEdge(1, 3, 4);

        assertFalse(graph.isDirected());
        assertEquals(1, graph.getEdges().size());

        List<Edge> fromNode1 = graph.getNeighbors(1);
        assertEquals(1, fromNode1.size());
        assertEquals(3, fromNode1.get(0).getTo());

        List<Edge> fromNode3 = graph.getNeighbors(3);
        assertEquals(1, fromNode3.size());
        assertEquals(1, fromNode3.get(0).getTo());
        assertEquals(4, fromNode3.get(0).getWeight());
    }

    @Test
    void addEdgeThrowsWhenNodeIsOutOfRange() {
        Graph graph = new Graph(3, true);

        assertThrows(InvalidInputException.class, () -> graph.addEdge(0, 2, 1));
        assertThrows(InvalidInputException.class, () -> graph.addEdge(1, 4, 1));
    }

    @Test
    void getEdgeIndexMatchesOnlyForwardDirectionInDirectedGraph() throws InvalidInputException {
        Graph graph = new Graph(3, true);
        graph.addEdge(1, 2, 5);

        assertEquals(0, graph.getEdgeIndex(1, 2));
        assertEquals(-1, graph.getEdgeIndex(2, 1));
    }

    @Test
    void getEdgeIndexMatchesBothDirectionsInUndirectedGraph() throws InvalidInputException {
        Graph graph = new Graph(3, false);
        graph.addEdge(1, 3, 4);

        assertEquals(0, graph.getEdgeIndex(1, 3));
        assertEquals(0, graph.getEdgeIndex(3, 1));
    }
}
