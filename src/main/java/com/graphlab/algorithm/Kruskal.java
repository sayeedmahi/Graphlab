package com.graphlab.algorithm;

import com.graphlab.model.Edge;
import com.graphlab.model.EdgeState;
import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.model.NodeState;
import com.graphlab.util.InvalidInputException;
import com.graphlab.util.NodeNames;
import java.util.ArrayList;
import java.util.List;

/*
 Kruskal's minimum spanning tree algorithm using simple group merging.
 */
public class Kruskal implements GraphAlgorithm {
    private Graph graph;
    private NodeState[] nodeStates;
    private EdgeState[] edgeStates;
    private String[] labels;
    private List<Integer> visitOrder;
    private List<GraphStep> steps;
    private int[] group;
    private boolean[] checked;
    @Override
    public List<GraphStep> run(Graph graph, int startNode) throws InvalidInputException {
        if (graph.isDirected()) {
            throw new InvalidInputException("Kruskal needs an undirected graph.");
        }
        setupFields(graph);
        addStep("Starting Kruskal.");
        int totalWeight=0;
        int edgeCount=graph.getEdges().size();
        for (int step=0; step<edgeCount; step++) {
            totalWeight=totalWeight+processNextEdge();
        }
        addStep("Kruskal finished. Total weight: " + totalWeight + ".");
        return steps;
    }
    private void setupFields(Graph graph) {
        int nodeCount=graph.getNodeCount();
        int edgeCount=graph.getEdges().size();
        this.graph=graph;
        this.nodeStates=new NodeState[nodeCount + 1];
        this.labels=new String[nodeCount + 1];
        this.group=new int[nodeCount + 1];
        this.edgeStates=new EdgeState[edgeCount];
        this.checked=new boolean[edgeCount];
        this.visitOrder=new ArrayList<>();
        this.steps=new ArrayList<>();
        initializeArrays(nodeCount, edgeCount);
    }
    private void initializeArrays(int nodeCount, int edgeCount) {
        for (int node=1; node<=nodeCount; node++) {
            nodeStates[node]=NodeState.UNVISITED;
            labels[node]="";
            group[node]=node;
        }
        for (int edgeIndex=0; edgeIndex<edgeCount; edgeIndex++) {
            edgeStates[edgeIndex]=EdgeState.NORMAL;
        }
    }
    private int processNextEdge() {
        int bestIndex=findCheapestUnchecked();
        Edge edge=graph.getEdges().get(bestIndex);
        int nodeA=edge.getFrom();
        int nodeB=edge.getTo();
        int weight=edge.getWeight();
        checked[bestIndex]=true;
        edgeStates[bestIndex]=EdgeState.ACTIVE;
        addStep("Checking edge " + NodeNames.toName(nodeA) + "-"
                + NodeNames.toName(nodeB) + " (weight " + weight + ").");
        return acceptOrRejectEdge(bestIndex, nodeA, nodeB, weight);
    }
    private int acceptOrRejectEdge(int edgeIndex, int nodeA, int nodeB, int weight) {
        if (group[nodeA]!=group[nodeB]) {
            mergeGroups(group[nodeA], group[nodeB]);
            edgeStates[edgeIndex]=EdgeState.ACCEPTED;
            nodeStates[nodeA]=NodeState.DISCOVERED;
            nodeStates[nodeB]=NodeState.DISCOVERED;
            addStep("Accepted edge " + NodeNames.toName(nodeA) + "-"
                    + NodeNames.toName(nodeB) + ".");
            return weight;
        }
        edgeStates[edgeIndex]=EdgeState.REJECTED;
        addStep("Rejected edge " + NodeNames.toName(nodeA) + "-"
                + NodeNames.toName(nodeB) + ", it would make a cycle.");
        return 0;
    }
    private int findCheapestUnchecked() {
        List<Edge> edges=graph.getEdges();
        int bestIndex=-1;
        for (int index=0; index<edges.size(); index++) {
            if (!checked[index]) {
                if (bestIndex==-1 || edges.get(index).getWeight()<edges.get(bestIndex).getWeight()) {
                    bestIndex=index;
                }
            }
        }
        return bestIndex;
    }
    private void mergeGroups(int oldGroup, int newGroup) {
        for (int node=1; node<=graph.getNodeCount(); node++) {
            if (group[node]==oldGroup) {
                group[node]=newGroup;
            }
        }
    }
    private void addStep(String message) {
        List<Integer> emptyFrontier=new ArrayList<>();
        steps.add(new GraphStep(nodeStates, edgeStates, emptyFrontier, visitOrder, labels, message));
    }
}
