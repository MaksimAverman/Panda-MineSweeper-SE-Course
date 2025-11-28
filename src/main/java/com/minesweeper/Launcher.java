package com.minesweeper;

/**
 * Launcher class for Fat JAR compatibility.
 * JavaFX Application classes cannot be the main class in shaded JARs
 * due to a module system limitation. This simple launcher bypasses that issue.
 * 
 * Usage: java -jar panda-minesweeper-1.0.0.jar
 */
public class Launcher {
    
    /**
     * Main entry point for the JAR file.
     * Delegates to the JavaFX Application main method.
     * 
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}

