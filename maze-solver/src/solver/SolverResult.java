package solver;

import java.util.List;
import java.util.Set;

import maze.Cell;

/**
 * Holds the outcome of a maze-solving attempt, including path, visited cells, and timing.
 */
public class SolverResult {

    private final List<Cell> path;
    private final Set<Cell> visited;
    private final String algorithm;
    private final long timeMs;
    private final boolean solved;

    /**
     * Creates a solver result with all statistics.
     *
     * @param path     ordered path from start to end (empty if unsolved)
     * @param visited  all cells explored during search
     * @param algorithm human-readable algorithm name
     * @param timeMs   elapsed time in milliseconds
     * @param solved   whether a path to the end was found
     */
    public SolverResult(List<Cell> path, Set<Cell> visited, String algorithm, long timeMs, boolean solved) {
        this.path = path;
        this.visited = visited;
        this.algorithm = algorithm;
        this.timeMs = timeMs;
        this.solved = solved;
    }

    /**
     * @return path from start to end, or empty list if not solved
     */
    public List<Cell> getPath() {
        return path;
    }

    /**
     * @return all cells visited during the search
     */
    public Set<Cell> getVisited() {
        return visited;
    }

    /**
     * @return algorithm name (e.g. "BFS", "DFS")
     */
    public String getAlgorithm() {
        return algorithm;
    }

    /**
     * @return execution time in milliseconds
     */
    public long getTimeMs() {
        return timeMs;
    }

    /**
     * @return true if a valid path was found
     */
    public boolean isSolved() {
        return solved;
    }

    /**
     * @return formatted summary of the solve attempt
     */
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(algorithm).append(" Result ===\n");
        sb.append("Solved: ").append(solved ? "Yes" : "No").append("\n");
        sb.append("Cells visited: ").append(visited.size()).append("\n");
        if (solved) {
            sb.append("Path length: ").append(path.size()).append(" cells\n");
        } else {
            sb.append("Path length: N/A (no path found)\n");
        }
        sb.append("Time: ").append(timeMs).append(" ms\n");
        return sb.toString();
    }
}
