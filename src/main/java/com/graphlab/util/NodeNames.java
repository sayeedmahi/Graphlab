package com.graphlab.util;

/*
 Converts between 1-based node numbers and letter names (A, B, C...).
 */
public class NodeNames {
    public static String toName(int node) {
        char letter=(char)('A' + node - 1);
        return String.valueOf(letter);
    }
    public static int toNumber(String text, int lineNumber) throws InvalidInputException {
        if (text!=null) {
            String trimmed=text.trim().toUpperCase();
            if (trimmed.length()==1 && trimmed.charAt(0)>='A' && trimmed.charAt(0)<='Z') {
                return trimmed.charAt(0)-'A'+1;
            }
        }
        if (lineNumber==0) {
            throw new InvalidInputException("'" + text + "' is not a node letter.");
        }
        throw new InvalidInputException(
                "Line " + lineNumber + ": '" + text + "' is not a node letter.");
    }
}
