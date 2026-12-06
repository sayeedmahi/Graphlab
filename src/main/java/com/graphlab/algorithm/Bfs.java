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
    @Override
    public List<GraphStep> run(Graph graph, int startNode) throws InvalidInputException {
        int n=graph.getNodeCount();
        if (startNode<1 || startNode>n) {
            throw new InvalidInputException(
                    "Start node must be between 1 and "+n+".");
        }
        NodeState[] nodeStates=new NodeState[n + 1];
        Arrays.fill(nodeStates,NodeState.UNVISITED);
        EdgeState[] edgeStates=new EdgeState[graph.getEdges().size()];
        Arrays.fill(edgeStates,EdgeState.NORMAL);
        String[] labels = new String[n + 1];
        Arrays.fill(labels, "");
        List<Integer> visitOrder=new ArrayList<>();
        Queue<Integer> queue=new LinkedList<>();
        List<GraphStep> steps=new ArrayList<>();
        addStep(steps, nodeStates, edgeStates, queue, visitOrder, labels,
                "Starting BFS from node " +startNode+ ".");
        nodeStates[startNode]=NodeState.DISCOVERED;
        queue.add(startNode);
        addStep(steps, nodeStates, edgeStates, queue, visitOrder, labels,
                "Discovered start node "+startNode+ ".");
        while (!queue.isEmpty()) {
            int u=queue.poll();
            nodeStates[u]=NodeState.CURRENT;
            addStep(steps, nodeStates, edgeStates, queue, visitOrder, labels,
                    "Visiting node " +u+ ".");
            for (Edge edge:graph.getNeighbors(u)) {
                int v=edge.getTo();
                int idx=graph.getEdgeIndex(u, v);
                EdgeState before=edgeStates[idx];
                edgeStates[idx]=EdgeState.ACTIVE;
                if (nodeStates[v]==NodeState.UNVISITED) {
                    nodeStates[v]=NodeState.DISCOVERED;
                    queue.add(v);
                    addStep(steps, nodeStates, edgeStates, queue, visitOrder, labels,
                            "Discovered node "+v+ " from " +u+".");
                } else {
                    addStep(steps, nodeStates, edgeStates, queue, visitOrder, labels,
                            "Node " +v+ " already seen, skipping.");
                    // Put the edge back how it was, so BFS tree edges stay highlighted.
                    edgeStates[idx]=before;
                }
            }
            nodeStates[u]=NodeState.DONE;
            visitOrder.add(u);
            addStep(steps, nodeStates, edgeStates, queue, visitOrder, labels,
                    "Finished node "+u+".");
        }
        addStep(steps, nodeStates, edgeStates, queue, visitOrder, labels,
                "BFS finished.");
        return steps;
    }
    private void addStep(
            List<GraphStep> steps,
            NodeState[] nodeStates,
            EdgeState[] edgeStates,
            Queue<Integer> queue,
            List<Integer> visitOrder,
            String[] labels,
            String message) {
        steps.add(new GraphStep(
                nodeStates,
                edgeStates,
                new ArrayList<>(queue),
                visitOrder,
                labels,
                message));
    }
}
