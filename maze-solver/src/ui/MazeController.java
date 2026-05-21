package ui;

import maze.Maze;
import solver.BFSSolver;
import solver.DFSSolver;
import solver.SolveListener;
import solver.Solver;
import solver.SolverResult;

/**
 * Application logic for maze generation and solving (UI-agnostic).
 */
public class MazeController {

    public static final int MIN_SIZE = 5;
    public static final int MAX_SIZE = 51;
    public static final int DEFAULT_SIZE = 15;

    private final Solver bfsSolver = new BFSSolver();
    private final Solver dfsSolver = new DFSSolver();

    private Maze maze;

    /**
     * Generates a new maze of the given size.
     *
     * @param size odd dimension between {@link #MIN_SIZE} and {@link #MAX_SIZE}
     * @throws IllegalArgumentException if size is invalid
     */
    public void generate(int size) {
        maze = new Maze(size);
        maze.generate();
    }

    /**
     * @return the current maze, or null if none generated yet
     */
    public Maze getMaze() {
        return maze;
    }

    /**
     * @return true if a maze has been generated
     */
    public boolean hasMaze() {
        return maze != null;
    }

    /**
     * Solves the current maze with BFS.
     *
     * @return solve result
     * @throws IllegalStateException if no maze exists
     */
    public SolverResult solveBfs() {
        requireMaze();
        return bfsSolver.solve(maze);
    }

    /**
     * Solves with BFS and reports each step to the listener.
     *
     * @param listener step callback (may be null)
     * @return solve result
     */
    public SolverResult solveBfs(SolveListener listener) {
        requireMaze();
        return bfsSolver.solve(maze, listener);
    }

    /**
     * Solves the current maze with DFS.
     *
     * @return solve result
     */
    public SolverResult solveDfs() {
        requireMaze();
        return dfsSolver.solve(maze);
    }

    /**
     * Solves with DFS and reports each step to the listener.
     *
     * @param listener step callback (may be null)
     * @return solve result
     */
    public SolverResult solveDfs(SolveListener listener) {
        requireMaze();
        return dfsSolver.solve(maze, listener);
    }

    /**
     * @return BFS solver instance
     */
    public Solver getBfsSolver() {
        return bfsSolver;
    }

    /**
     * @return DFS solver instance
     */
    public Solver getDfsSolver() {
        return dfsSolver;
    }

    /**
     * Validates maze size for generation.
     *
     * @param size proposed size
     * @return error message, or null if valid
     */
    public static String validateSize(int size) {
        if (size < MIN_SIZE || size > MAX_SIZE) {
            return "Size must be between " + MIN_SIZE + " and " + MAX_SIZE + ".";
        }
        if (size % 2 == 0) {
            return "Size must be an odd number.";
        }
        return null;
    }

    /**
     * Normalizes size to the nearest valid odd value in range.
     *
     * @param size input size
     * @return valid odd size
     */
    public static int normalizeSize(int size) {
        if (size < MIN_SIZE) {
            return MIN_SIZE;
        }
        if (size > MAX_SIZE) {
            return MAX_SIZE;
        }
        if (size % 2 == 0) {
            return size + 1 <= MAX_SIZE ? size + 1 : size - 1;
        }
        return size;
    }

    private void requireMaze() {
        if (maze == null) {
            throw new IllegalStateException("No maze generated");
        }
    }
}
