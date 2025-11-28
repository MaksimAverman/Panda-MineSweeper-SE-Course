package com.minesweeper;

/**
 * Launcher class for the executable JAR.
 * 
 * This class is needed because JavaFX Application classes cannot be
 * the main class in shaded/fat JARs due to Java module system restrictions.
 * The Launcher acts as a bridge that calls the actual JavaFX Main class.
 * 
 * Usage: java -jar panda-minesweeper-executable.jar
 */
public class Launcher {
    
    /**
     * Main entry point for the executable JAR.
     * Delegates to the JavaFX Application main method.
     * 
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}

