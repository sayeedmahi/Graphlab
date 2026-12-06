package com.graphlab.algorithm;

import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.model.NodeState;
import com.graphlab.util.InvalidInputException;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DfsTest {

    private Graph createSampleGraph() throws InvalidInputException {
        Graph graph = new Graph(5, false);
        graph.addEdge(1, 2, 1);
        graph.addEdge(1, 3, 1);
        graph.addEdge(2, 4, 1);
        return graph;
    }

    @Test
    void visitOrderMatchesDepthFirstFinishOrder() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Dfs dfs = new Dfs();

        List<GraphStep> steps = dfs.run(graph, 1);
        GraphStep lastStep = steps.get(steps.size() - 1);

        assertEquals(List.of(4, 2, 3, 1), lastStep.getVisitOrder());
    }

    @Test
    void unreachableNodeRemainsUnvisitedInLastStep() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Dfs dfs = new Dfs();

        List<GraphStep> steps = dfs.run(graph, 1);
        GraphStep lastStep = steps.get(steps.size() - 1);

        assertEquals(NodeState.UNVISITED, lastStep.getNodeStates()[5]);
    }

    @Test
    void firstStepShowsAllNodesUnvisited() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Dfs dfs = new Dfs();

        List<GraphStep> steps = dfs.run(graph, 1);
        GraphStep firstStep = steps.get(0);

        for (int node = 1; node <= 5; node++) {
            assertEquals(NodeState.UNVISITED, firstStep.getNodeStates()[node]);
        }
    }

    @Test
    void startNodeZeroThrowsInvalidInputException() throws InvalidInputException {
        Graph graph = createSampleGraph();
        Dfs dfs = new Dfs();

        assertThrows(InvalidInputException.class, () -> dfs.run(graph, 0));
    }
}
