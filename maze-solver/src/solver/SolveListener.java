package solver;

import java.util.Set;

import maze.Cell;

/**
 * Observes search progress for step-by-step visualization.
 */
public interface SolveListener {

    /**
     * Called when the search visits or processes a cell.
     *
     * @param cell            the cell being highlighted
     * @param current         the active cell (may equal {@code cell})
     * @param visitedSnapshot immutable copy of all visited cells so far
     * @return {@code false} to stop the search early
     */
    boolean onStep(Cell cell, Cell current, Set<Cell> visitedSnapshot);
}
