package com.graphlab.util;

import com.graphlab.model.Graph;

/*
 Parses text input into a Graph instance and validates line formats.
 */
public class InputParser {

    public static Graph parse(String text, boolean directed) throws InvalidInputException {
        if (text==null || text.trim().isEmpty()) {
            throw new InvalidInputException("Input is empty.");
        }
        String[] lines=text.split("\\r?\\n");
        Graph graph=null;
        for (int i=0; i<lines.length; i++) {
            int lineNumber=i+1;
            String trimmed=lines[i].trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts=trimmed.split("\\s+");
            if (graph==null) {
                if (parts.length!=1) {
                    throw new InvalidInputException(
                            "Line " +lineNumber+": expected a single node count.");
                }
                int nodeCount=parseInt(parts[0], lineNumber);
                if (nodeCount<1 || nodeCount>20) {
                    throw new InvalidInputException(
                            "Line "+lineNumber +": node count must be between 1 and 20.");
                }
                graph=new Graph(nodeCount, directed);
            } else {
                if (parts.length<2 || parts.length>3) {
                    throw new InvalidInputException(
                            "Line "+lineNumber+": edge must have 2 or 3 numbers.");
                }
                int from=parseInt(parts[0], lineNumber);
                int to=parseInt(parts[1], lineNumber);
                int weight=(parts.length==3)? parseInt(parts[2], lineNumber): 1;
                graph.addEdge(from, to, weight);
            }
        }
        return graph;
    }

    private static int parseInt(String token, int lineNumber) throws InvalidInputException {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(
                    "Line "+lineNumber + ": '" +token+ "' is not a whole number.");
        }
    }
}
