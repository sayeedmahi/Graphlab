package com.graphlab.algorithm;

import com.graphlab.model.EdgeState;
import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.model.NodeState;
import com.graphlab.util.InvalidInputException;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BfsTest {

    private Graph createSampleGraph() throws InvalidInputException {
        Graph graph = new Graph(5, false);
        graph.addEdge(1, 2, 1);
        graph.addEdge(1, 3, 1);
        graph.addEdge(2, 4, 1);
        return graph;
    }

    @Test
    void visitOrderMatchesBreadthFirstOrder() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Bfs bfs = new Bfs();

        List<GraphStep> steps = bfs.run(graph, 1);
        GraphStep lastStep = steps.get(steps.size() - 1);

        assertEquals(List.of(1, 2, 3, 4), lastStep.getVisitOrder());
    }

    @Test
    void unreachableNodeRemainsUnvisitedInLastStep() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Bfs bfs = new Bfs();

        List<GraphStep> steps = bfs.run(graph, 1);
        GraphStep lastStep = steps.get(steps.size() - 1);

        assertEquals(NodeState.UNVISITED, lastStep.getNodeStates()[5]);
    }

    @Test
    void firstStepShowsAllNodesUnvisited() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Bfs bfs = new Bfs();

        List<GraphStep> steps = bfs.run(graph, 1);
        GraphStep firstStep = steps.get(0);

        for (int node = 1; node <= 5; node++) {
            assertEquals(NodeState.UNVISITED, firstStep.getNodeStates()[node]);
        }
    }

    @Test
    void startNodeZeroThrowsInvalidInputException() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Bfs bfs = new Bfs();

        assertThrows(InvalidInputException.class, () -> bfs.run(graph, 0));
    }

    @Test
    void treeEdgesRemainActiveInLastStep() throws InvalidInputException {
        Graph graph = createSampleGraph();
        // Add a non-tree edge between 2 and 3 (both already discovered from 1).
        graph.addEdge(2, 3, 1);
        Bfs bfs = new Bfs();

        List<GraphStep> steps = bfs.run(graph, 1);
        GraphStep lastStep = steps.get(steps.size() - 1);
        EdgeState[] edgeStates = lastStep.getEdgeStates();

        assertEquals(EdgeState.ACTIVE, edgeStates[graph.getEdgeIndex(1, 2)]);
        assertEquals(EdgeState.ACTIVE, edgeStates[graph.getEdgeIndex(1, 3)]);
        assertEquals(EdgeState.ACTIVE, edgeStates[graph.getEdgeIndex(2, 4)]);
        assertEquals(EdgeState.NORMAL, edgeStates[graph.getEdgeIndex(2, 3)]);
    }

    @Test
    void pathEdgesRemainActiveInLastStep() throws InvalidInputException {
        Graph graph = new Graph(3, false);
        graph.addEdge(1, 2, 1);
        graph.addEdge(2, 3, 1);
        Bfs bfs = new Bfs();

        List<GraphStep> steps = bfs.run(graph, 1);
        GraphStep lastStep = steps.get(steps.size() - 1);

        assertEquals(EdgeState.ACTIVE, lastStep.getEdgeStates()[0]);
        assertEquals(EdgeState.ACTIVE, lastStep.getEdgeStates()[1]);
    }
}
