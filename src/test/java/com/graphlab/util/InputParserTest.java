package com.graphlab.util;

import com.graphlab.model.Edge;
import com.graphlab.model.Graph;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputParserTest {

    @Test
    void validDirectedInputBuildsExpectedGraph() throws InvalidInputException {
        String input = "3\n1 2 5\n2 3 7\n";
        Graph graph = InputParser.parse(input, true);

        assertEquals(3, graph.getNodeCount());
        assertTrue(graph.isDirected());

        List<Edge> edges = graph.getEdges();
        assertEquals(2, edges.size());
        assertEquals(1, edges.get(0).getFrom());
        assertEquals(2, edges.get(0).getTo());
        assertEquals(5, edges.get(0).getWeight());
        assertEquals(2, edges.get(1).getFrom());
        assertEquals(3, edges.get(1).getTo());
        assertEquals(7, edges.get(1).getWeight());
    }

    @Test
    void missingWeightDefaultsToOne() throws InvalidInputException {
        String input = "2\n1 2\n";
        Graph graph = InputParser.parse(input, false);

        assertEquals(1, graph.getEdges().size());
        assertEquals(1, graph.getEdges().get(0).getWeight());
    }

    @Test
    void emptyTextThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> InputParser.parse("", true));
        assertThrows(InvalidInputException.class, () -> InputParser.parse("   \n  ", false));
    }

    @Test
    void nodeCountZeroThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> InputParser.parse("0\n1 2\n", true));
    }

    @Test
    void nonNumericEdgeTokenThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> InputParser.parse("3\n1 x\n", true));
    }

    @Test
    void outOfRangeNodeThrowsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> InputParser.parse("3\n1 4\n", true));
    }
}
