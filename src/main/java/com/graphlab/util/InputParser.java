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
        for (int index=0; index<lines.length; index++) {
            int lineNumber=index + 1;
            String trimmed=lines[index].trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts=trimmed.split("\\s+");
            if (graph==null) {
                graph=new Graph(parseNodeCount(parts, lineNumber), directed);
            } else {
                parseEdgeLine(graph, parts, lineNumber);
            }
        }
        return graph;
    }
    private static int parseNodeCount(String[] parts, int lineNumber) throws InvalidInputException {
        if (parts.length!=1) {
            throw new InvalidInputException(
                    "Line " + lineNumber + ": expected a single node count.");
        }
        int nodeCount=parseInt(parts[0], lineNumber);
        if (nodeCount<1 || nodeCount>20) {
            throw new InvalidInputException(
                    "Line " + lineNumber + ": node count must be between 1 and 20.");
        }
        return nodeCount;
    }
    private static void parseEdgeLine(Graph graph, String[] parts, int lineNumber)
            throws InvalidInputException {
        if (parts.length<2 || parts.length>3) {
            throw new InvalidInputException(
                    "Line " + lineNumber + ": edge must have 2 or 3 numbers.");
        }
        int fromNode=NodeNames.toNumber(parts[0], lineNumber);
        int toNode=NodeNames.toNumber(parts[1], lineNumber);
        int weight=1;
        if (parts.length==3) {
            weight=parseInt(parts[2], lineNumber);
        }
        graph.addEdge(fromNode, toNode, weight);
    }
    private static int parseInt(String token, int lineNumber) throws InvalidInputException {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(
                    "Line " + lineNumber + ": '" + token + "' is not a whole number.");
        }
    }
}
