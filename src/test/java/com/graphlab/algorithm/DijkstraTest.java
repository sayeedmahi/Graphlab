package com.graphlab.algorithm;

import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.model.NodeState;
import com.graphlab.util.InvalidInputException;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DijkstraTest {

    private Graph createSampleGraph() throws InvalidInputException {
        Graph graph = new Graph(5, false);
        graph.addEdge(1, 2, 4);
        graph.addEdge(1, 3, 1);
        graph.addEdge(3, 2, 2);
        graph.addEdge(2, 4, 1);
        return graph;
    }

    @Test
    void shortestDistancesAppearInLastStepLabels() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Dijkstra dijkstra = new Dijkstra();

        List<GraphStep> steps = dijkstra.run(graph, 1);
        GraphStep lastStep = steps.get(steps.size() - 1);
        String[] labels = lastStep.getLabels();

        assertEquals("0", labels[1]);
        assertEquals("3", labels[2]);
        assertEquals("1", labels[3]);
        assertEquals("4", labels[4]);
        assertEquals("INF", labels[5]);
    }

    @Test
    void visitOrderMatchesShortestDistanceOrder() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Dijkstra dijkstra = new Dijkstra();

        List<GraphStep> steps = dijkstra.run(graph, 1);
        GraphStep lastStep = steps.get(steps.size() - 1);

        assertEquals(List.of(1, 3, 2, 4), lastStep.getVisitOrder());
    }

    @Test
    void unreachableNodeRemainsUnvisitedInLastStep() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Dijkstra dijkstra = new Dijkstra();

        List<GraphStep> steps = dijkstra.run(graph, 1);
        GraphStep lastStep = steps.get(steps.size() - 1);

        assertEquals(NodeState.UNVISITED, lastStep.getNodeStates()[5]);
    }

    @Test
    void negativeWeightEdgeThrowsInvalidInputException() throws InvalidInputException {
        Graph graph = new Graph(3, true);
        graph.addEdge(1, 2, -2);
        Dijkstra dijkstra = new Dijkstra();

        assertThrows(InvalidInputException.class, () -> dijkstra.run(graph, 1));
    }

    @Test
    void startNodeZeroThrowsInvalidInputException() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Dijkstra dijkstra = new Dijkstra();

        assertThrows(InvalidInputException.class, () -> dijkstra.run(graph, 0));
    }
}
