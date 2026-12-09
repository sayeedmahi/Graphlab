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
        int n=graph.getNodeCount();
        if (startNode<1 || startNode>n) {
            throw new InvalidInputException(
                    "Start node must be between 1 and " + n + ".");
        }
        for (Edge edge:graph.getEdges()) {
            if (edge.getWeight()<0) {
                throw new InvalidInputException(
                        "Dijkstra does not allow negative weights (edge "
                                + edge.getFrom() + " to " + edge.getTo() + ").");
            }
        }
        this.graph=graph;
        this.nodeStates=new NodeState[n + 1];
        Arrays.fill(this.nodeStates, NodeState.UNVISITED);
        this.edgeStates=new EdgeState[graph.getEdges().size()];
        Arrays.fill(this.edgeStates, EdgeState.NORMAL);
        this.labels=new String[n + 1];
        Arrays.fill(this.labels, "INF");
        this.visitOrder=new ArrayList<>();
        this.steps=new ArrayList<>();
        this.dist=new int[n+1];
        Arrays.fill(this.dist, Integer.MAX_VALUE);
        this.parentEdge=new int[n+1];
        Arrays.fill(this.parentEdge, -1);
        this.dist[startNode]=0;
        this.labels[startNode]="0";
        this.nodeStates[startNode]=NodeState.DISCOVERED;
        addStep("Starting Dijkstra from node " + startNode + ".");
        int u=findClosest();
        while (u!=-1) {
            nodeStates[u]=NodeState.CURRENT;
            addStep("Closest unfinished node is " + u + " (distance " + dist[u] + ").");
            for (Edge edge:graph.getNeighbors(u)) {
                int v=edge.getTo();
                int idx=graph.getEdgeIndex(u, v);
                if (nodeStates[v]==NodeState.DONE) {
                    continue;
                }
                int newDist=dist[u]+edge.getWeight();
                if (newDist<dist[v]) {
                    if (parentEdge[v]!=-1) {
                        edgeStates[parentEdge[v]]=EdgeState.NORMAL;
                    }
                    dist[v]=newDist;
                    labels[v]=String.valueOf(newDist);
                    parentEdge[v]=idx;
                    edgeStates[idx]=EdgeState.ACTIVE;
                    nodeStates[v]=NodeState.DISCOVERED;
                    addStep("Distance to " + v + " improved to " + newDist + " via " + u + ".");
                } else {
                    EdgeState before=edgeStates[idx];
                    edgeStates[idx]=EdgeState.ACTIVE;
                    addStep("Path to " + v + " via " + u + " is not shorter.");
                    edgeStates[idx]=before;
                }
            }
            nodeStates[u]=NodeState.DONE;
            visitOrder.add(u);
            addStep("Finished node " + u + ".");
            u=findClosest();
        }
        addStep("Dijkstra finished.");
        return steps;
    }
    private int findClosest() {
        int bestNode=-1;
        int bestDist=Integer.MAX_VALUE;
        for (int i=1; i<=graph.getNodeCount(); i++) {
            if (nodeStates[i]!=NodeState.DONE && dist[i]<bestDist) {
                bestDist=dist[i];
                bestNode=i;
            }
        }
        return bestNode;
    }
    private void addStep(String message) {
        List<Integer> frontier=new ArrayList<>();
        for (int i=1; i<=graph.getNodeCount(); i++) {
            if (nodeStates[i]!=NodeState.DONE && dist[i]!=Integer.MAX_VALUE) {
                frontier.add(i);
            }
        }
        steps.add(new GraphStep(nodeStates, edgeStates, frontier, visitOrder, labels, message));
    }
}
