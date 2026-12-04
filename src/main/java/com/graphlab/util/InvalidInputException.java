package com.graphlab.util;

/*
 Thrown when graph input or node parameters are invalid.
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
