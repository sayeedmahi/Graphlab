package com.graphlab.algorithm;

import com.graphlab.model.Edge;
import com.graphlab.model.EdgeState;
import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.model.NodeState;
import com.graphlab.util.InvalidInputException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
 Depth-First Search algorithm using recursion and recording step-by-step snapshots.
 */
public class Dfs implements GraphAlgorithm {
    private Graph graph;
    private NodeState[] nodeStates;
    private EdgeState[] edgeStates;
    private String[] labels;
    private List<Integer> visitOrder;
    private List<GraphStep> steps;
    private List<Integer> path;
    @Override
    public List<GraphStep> run(Graph graph, int startNode) throws InvalidInputException {
        int n=graph.getNodeCount();
        if (startNode<1 || startNode>n) {
            throw new InvalidInputException(
                    "Start node must be between 1 and " +n+ ".");
        }
        // Reset all fields for a clean run so repeated calls do not share old state.
        this.graph=graph;
        this.nodeStates=new NodeState[n + 1];
        Arrays.fill(this.nodeStates, NodeState.UNVISITED);
        this.edgeStates=new EdgeState[graph.getEdges().size()];
        Arrays.fill(this.edgeStates, EdgeState.NORMAL);
        this.labels=new String[n + 1];
        Arrays.fill(this.labels, "");
        this.visitOrder=new ArrayList<>();
        this.steps=new ArrayList<>();
        this.path=new ArrayList<>();
        addStep("Starting DFS from node " +startNode+ ".");
        visit(startNode);
        addStep("DFS finished.");
        return steps;
    }
    private void visit(int u) {
        nodeStates[u]=NodeState.CURRENT;
        path.add(u);
        addStep("Visiting node " +u+ ".");
        for (Edge edge:graph.getNeighbors(u)) {
            int v=edge.getTo();
            int idx=graph.getEdgeIndex(u, v);
            EdgeState before=edgeStates[idx];
            edgeStates[idx]=EdgeState.ACTIVE;
            if (nodeStates[v]==NodeState.UNVISITED) {
                addStep("Going from " +u+ " to " +v+ ".");
                visit(v);
                nodeStates[u]=NodeState.CURRENT;
                addStep("Back at node " +u+ ".");
            } else {
                addStep("Node " +v+ " already seen, skipping.");
                // Put the edge back how it was, so DFS tree edges stay highlighted.
                edgeStates[idx]=before;
            }
        }
        nodeStates[u]=NodeState.DONE;
        visitOrder.add(u);
        // Remove by last index rather than value so Integer/int overload is unambiguous.
        path.remove(path.size()-1);
        addStep("Finished node " +u+ ".");
    }
    private void addStep(String message) {
        steps.add(new GraphStep(nodeStates, edgeStates, path, visitOrder, labels, message));
    }
}
