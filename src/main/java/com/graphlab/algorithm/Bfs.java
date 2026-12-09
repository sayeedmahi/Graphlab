package com.graphlab.algorithm;

import com.graphlab.model.Edge;
import com.graphlab.model.EdgeState;
import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.model.NodeState;
import com.graphlab.util.InvalidInputException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/*
 Breadth-First Search algorithm that records step-by-step snapshots.
 */
public class Bfs implements GraphAlgorithm {
    private Graph graph;
    private NodeState[] nodeStates;
    private EdgeState[] edgeStates;
    private String[] labels;
    private List<Integer> visitOrder;
    private List<GraphStep> steps;
    private Queue<Integer> queue;
    @Override
    public List<GraphStep> run(Graph graph, int startNode) throws InvalidInputException {
        int nodeCount=graph.getNodeCount();
        if (startNode<1 || startNode>nodeCount) {
            throw new InvalidInputException("Start node must be between 1 and " + nodeCount + ".");
        }
        setupFields(graph);
        addStep("Starting BFS from node " + startNode + ".");
        nodeStates[startNode]=NodeState.DISCOVERED;
        queue.add(startNode);
        addStep("Discovered start node " + startNode + ".");
        while (!queue.isEmpty()) {
            processCurrentNode(queue.poll());
        }
        addStep("BFS finished.");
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
        this.queue=new LinkedList<>();
    }
    private void processCurrentNode(int currentNode) {
        nodeStates[currentNode]=NodeState.CURRENT;
        addStep("Visiting node " + currentNode + ".");
        for (Edge edge:graph.getNeighbors(currentNode)) {
            exploreNeighbor(currentNode, edge.getTo());
        }
        nodeStates[currentNode]=NodeState.DONE;
        visitOrder.add(currentNode);
        addStep("Finished node " + currentNode + ".");
    }
    private void exploreNeighbor(int currentNode, int neighborNode) {
        int edgeIndex=graph.getEdgeIndex(currentNode, neighborNode);
        EdgeState before=edgeStates[edgeIndex];
        edgeStates[edgeIndex]=EdgeState.ACTIVE;
        if (nodeStates[neighborNode]==NodeState.UNVISITED) {
            nodeStates[neighborNode]=NodeState.DISCOVERED;
            queue.add(neighborNode);
            addStep("Discovered node " + neighborNode + " from " + currentNode + ".");
        } else {
            addStep("Node " + neighborNode + " already seen, skipping.");
            edgeStates[edgeIndex]=before;
        }
    }
    private void addStep(String message) {
        steps.add(new GraphStep(
                nodeStates, edgeStates, new ArrayList<>(queue), visitOrder, labels, message));
    }
}
