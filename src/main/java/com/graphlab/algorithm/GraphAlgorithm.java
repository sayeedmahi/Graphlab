package com.graphlab.algorithm;

import com.graphlab.model.Graph;
import com.graphlab.model.GraphStep;
import com.graphlab.util.InvalidInputException;
import java.util.List;

/**
 * Common contract for graph algorithms that produce step-by-step playback snapshots.
 */
public interface GraphAlgorithm {

    List<GraphStep> run(Graph graph, int startNode) throws InvalidInputException;
}
