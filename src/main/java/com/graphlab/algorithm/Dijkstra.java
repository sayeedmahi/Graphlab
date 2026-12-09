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
 Dijkstra's shortest-path algorithm using a linear scan and recording step-by-step snapshots.
 */
public class Dijkstra implements GraphAlgorithm {
    private Graph graph;
    private NodeState[] nodeStates;
    private EdgeState[] edgeStates;
    private String[] labels;
    private List<Integer> visitOrder;
    private List<GraphStep> steps;
    private int[] dist;
    private int[] parentEdge;
    @Override
    public List<GraphStep> run(Graph graph, int startNode) throws InvalidInputException {
        validateInput(graph, startNode);
        setupFields(graph, startNode);
        addStep("Starting Dijkstra from node " + NodeNames.toName(startNode) + ".");
        int currentNode=findClosest();
        while (currentNode!=-1) {
            relaxNeighbors(currentNode);
            nodeStates[currentNode]=NodeState.DONE;
            visitOrder.add(currentNode);
            addStep("Finished node " + NodeNames.toName(currentNode) + ".");
            currentNode = findClosest();
        }
        addStep("Dijkstra finished.");
        return steps;
    }
    private void validateInput(Graph graph, int startNode) throws InvalidInputException {
        int nodeCount=graph.getNodeCount();
        if (startNode<1 || startNode>nodeCount) {
            throw new InvalidInputException(
                    "Start node must be between A and " + NodeNames.toName(nodeCount) + ".");
        }
        for (Edge edge:graph.getEdges()) {
            if (edge.getWeight()<0) {
                throw new InvalidInputException(
                        "Dijkstra does not allow negative weights (edge "
                                + NodeNames.toName(edge.getFrom()) + " to "
                                + NodeNames.toName(edge.getTo()) + ").");
            }
        }
    }
    private void setupFields(Graph graph, int startNode) {
        int nodeCount=graph.getNodeCount();
        this.graph=graph;
        this.nodeStates=new NodeState[nodeCount + 1];
        Arrays.fill(this.nodeStates, NodeState.UNVISITED);
        this.edgeStates=new EdgeState[graph.getEdges().size()];
        Arrays.fill(this.edgeStates, EdgeState.NORMAL);
        this.labels=new String[nodeCount + 1];
        Arrays.fill(this.labels, "INF");
        this.visitOrder=new ArrayList<>();
        this.steps=new ArrayList<>();
        this.dist=new int[nodeCount + 1];
        Arrays.fill(this.dist, Integer.MAX_VALUE);
        this.parentEdge=new int[nodeCount + 1];
        Arrays.fill(this.parentEdge, -1);
        this.dist[startNode]=0;
        this.labels[startNode]="0";
        this.nodeStates[startNode]=NodeState.DISCOVERED;
    }
    private void relaxNeighbors(int currentNode) {
        nodeStates[currentNode]=NodeState.CURRENT;
        addStep("Closest unfinished node is " + NodeNames.toName(currentNode)
                + " (distance " + dist[currentNode] + ").");
        for (Edge edge : graph.getNeighbors(currentNode)) {
            if (nodeStates[edge.getTo()]!=NodeState.DONE) {
                relaxEdge(currentNode, edge);
            }
        }
    }
    private void relaxEdge(int currentNode, Edge edge) {
        int neighborNode=edge.getTo();
        int edgeIndex=graph.getEdgeIndex(currentNode, neighborNode);
        int newDist=dist[currentNode] + edge.getWeight();
        if (newDist<dist[neighborNode]) {
            if (parentEdge[neighborNode]!=-1) {
                edgeStates[parentEdge[neighborNode]]=EdgeState.NORMAL;
            }
            dist[neighborNode]=newDist;
            labels[neighborNode]=String.valueOf(newDist);
            parentEdge[neighborNode]=edgeIndex;
            edgeStates[edgeIndex]=EdgeState.ACTIVE;
            nodeStates[neighborNode]=NodeState.DISCOVERED;
            addStep("Distance to " + NodeNames.toName(neighborNode) + " improved to "
                    + newDist + " via " + NodeNames.toName(currentNode) + ".");
        } else {
            EdgeState before=edgeStates[edgeIndex];
            edgeStates[edgeIndex]=EdgeState.ACTIVE;
            addStep("Path to " + NodeNames.toName(neighborNode) + " via "
                    + NodeNames.toName(currentNode) + " is not shorter.");
            edgeStates[edgeIndex]=before;
        }
    }
    private int findClosest() {
        int bestNode=-1;
        int bestDist=Integer.MAX_VALUE;
        for (int node=1; node<=graph.getNodeCount(); node++) {
            if (nodeStates[node]!=NodeState.DONE && dist[node]<bestDist) {
                bestDist=dist[node];
                bestNode=node;
            }
        }
        return bestNode;
    }
    private void addStep(String message) {
        List<Integer> frontier=new ArrayList<>();
        for (int node=1; node<=graph.getNodeCount(); node++) {
            if (nodeStates[node]!=NodeState.DONE && dist[node]!=Integer.MAX_VALUE) {
                frontier.add(node);
            }
        }
        steps.add(new GraphStep(nodeStates, edgeStates, frontier, visitOrder, labels, message));
    }
}
