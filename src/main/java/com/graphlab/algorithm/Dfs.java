package com.graphlab.algorithm;

import com.graphlab.model.Edge;
import com.graphlab.model.EdgeState;
import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.model.NodeState;
import com.graphlab.util.InvalidInputException;
import com.graphlab.util.NodeNames;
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
        int nodeCount=graph.getNodeCount();
        if (startNode<1 || startNode>nodeCount) {
            throw new InvalidInputException(
                    "Start node must be between A and " + NodeNames.toName(nodeCount) + ".");
        }
        setupFields(graph);
        addStep("Starting DFS from node " + NodeNames.toName(startNode) + ".");
        visit(startNode);
        addStep("DFS finished.");
        return steps;
    }
    private void setupFields(Graph graph) {
        int nodeCount=graph.getNodeCount();
        this.graph=graph;
        this.nodeStates=new NodeState[nodeCount + 1];
        Arrays.fill(this.nodeStates, NodeState.UNVISITED);
        this.edgeStates=new EdgeState[graph.getEdges().size()];
        Arrays.fill(this.edgeStates, EdgeState.NORMAL);
        this.labels=new String[nodeCount + 1];
        Arrays.fill(this.labels, "");
        this.visitOrder=new ArrayList<>();
        this.steps=new ArrayList<>();
        this.path=new ArrayList<>();
    }
    private void visit(int currentNode) {
        nodeStates[currentNode]=NodeState.CURRENT;
        path.add(currentNode);
        addStep("Visiting node " + NodeNames.toName(currentNode) + ".");
        for (Edge edge : graph.getNeighbors(currentNode)) {
            exploreNeighbor(currentNode, edge.getTo());
        }
        nodeStates[currentNode]=NodeState.DONE;
        visitOrder.add(currentNode);
        path.remove(path.size()-1);
        addStep("Finished node " + NodeNames.toName(currentNode) + ".");
    }
    private void exploreNeighbor(int currentNode, int neighborNode) {
        int edgeIndex=graph.getEdgeIndex(currentNode, neighborNode);
        EdgeState before=edgeStates[edgeIndex];
        edgeStates[edgeIndex]=EdgeState.ACTIVE;
        if (nodeStates[neighborNode]==NodeState.UNVISITED) {
            addStep("Going from " + NodeNames.toName(currentNode)
                    + " to " + NodeNames.toName(neighborNode) + ".");
            visit(neighborNode);
            nodeStates[currentNode]=NodeState.CURRENT;
            addStep("Back at node " + NodeNames.toName(currentNode) + ".");
        } else {
            addStep("Node " + NodeNames.toName(neighborNode) + " already seen, skipping.");
            edgeStates[edgeIndex]=before;
        }
    }
    private void addStep(String message) {
        steps.add(new GraphStep(nodeStates, edgeStates, path, visitOrder, labels, message));
    }
}
