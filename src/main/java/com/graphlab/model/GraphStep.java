package com.graphlab.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
 Immutable snapshot of the graph visualization state at a single algorithm step.
 */
public class GraphStep {
    private final NodeState[] nodeStates;
    private final EdgeState[] edgeStates;
    private final List<Integer> frontier;
    private final List<Integer> visitOrder;
    private final String[] labels;
    private final String message;
    public GraphStep(
            NodeState[] nodeStates,
            EdgeState[] edgeStates,
            List<Integer> frontier,
            List<Integer> visitOrder,
            String[] labels,
            String message) {
        this.nodeStates=Arrays.copyOf(nodeStates, nodeStates.length);
        this.edgeStates=Arrays.copyOf(edgeStates, edgeStates.length);
        this.frontier=new ArrayList<>(frontier);
        this.visitOrder=new ArrayList<>(visitOrder);
        this.labels=Arrays.copyOf(labels, labels.length);
        this.message= message;
    }
    public NodeState[] getNodeStates() {
        return nodeStates;
    }
    public EdgeState[] getEdgeStates() {
        return edgeStates;
    }
    public List<Integer> getFrontier() {
        return frontier;
    }
    public List<Integer> getVisitOrder() {
        return visitOrder;
    }
    public String[] getLabels() {
        return labels;
    }
    public String getMessage() {
        return message;
    }
}
