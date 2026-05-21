package solver;

import maze.Maze;

/**
 * Contract for maze path-finding algorithms.
 */
public interface Solver {

    /**
     * Attempts to find a path from start to end in the given maze.
     *
     * @param maze the maze to solve
     * @return result containing path, visited set, timing, and success flag
     */
    SolverResult solve(Maze maze);

    /**
     * Solves the maze and notifies the listener after each explored cell.
     *
     * @param maze     the maze to solve
     * @param listener step callback; may be null for no callbacks
     * @return solve result
     */
    SolverResult solve(Maze maze, SolveListener listener);

    /**
     * @return display name of the algorithm (e.g. "BFS")
     */
    String getName();
}
