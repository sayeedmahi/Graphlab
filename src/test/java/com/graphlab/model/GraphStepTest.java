package com.graphlab.model;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GraphStepTest {

    @Test
    void gettersReturnValuesPassedToConstructor() {
        NodeState[] nodeStates = {null, NodeState.CURRENT, NodeState.UNVISITED};
        EdgeState[] edgeStates = {EdgeState.ACTIVE};
        List<Integer> frontier = new ArrayList<>(List.of(2));
        List<Integer> visitOrder = new ArrayList<>(List.of(1));
        String[] labels = {null, "d=0", "d=inf"};
        String message = "Visiting node 1";

        GraphStep step = new GraphStep(
                nodeStates, edgeStates, frontier, visitOrder, labels, message);

        assertArrayEquals(nodeStates, step.getNodeStates());
        assertArrayEquals(edgeStates, step.getEdgeStates());
        assertEquals(frontier, step.getFrontier());
        assertEquals(visitOrder, step.getVisitOrder());
        assertArrayEquals(labels, step.getLabels());
        assertEquals(message, step.getMessage());
    }

    @Test
    void mutatingOriginalArraysAndListsDoesNotAffectStep() {
        NodeState[] nodeStates = {null, NodeState.DISCOVERED, NodeState.UNVISITED};
        EdgeState[] edgeStates = {EdgeState.NORMAL};
        List<Integer> frontier = new ArrayList<>(List.of(1));
        List<Integer> visitOrder = new ArrayList<>(List.of(1));
        String[] labels = {null, "0", "inf"};

        GraphStep step = new GraphStep(
                nodeStates, edgeStates, frontier, visitOrder, labels, "Initial step");

        // Mutate the original inputs after creating the snapshot.
        nodeStates[1] = NodeState.DONE;
        edgeStates[0] = EdgeState.ACTIVE;
        frontier.add(2);
        visitOrder.add(2);
        labels[1] = "done";

        assertArrayEquals(
                new NodeState[] {null, NodeState.DISCOVERED, NodeState.UNVISITED},
                step.getNodeStates());
        assertArrayEquals(new EdgeState[] {EdgeState.NORMAL}, step.getEdgeStates());
        assertEquals(List.of(1), step.getFrontier());
        assertEquals(List.of(1), step.getVisitOrder());
        assertArrayEquals(new String[] {null, "0", "inf"}, step.getLabels());
    }
}
