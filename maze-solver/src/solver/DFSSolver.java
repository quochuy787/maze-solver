package solver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

import maze.Cell;
import maze.Maze;

/**
 * Depth-first search solver using a LIFO stack.
 */
public class DFSSolver implements Solver {

    private static final int[][] MOVES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    @Override
    public SolverResult solve(Maze maze) {
        return solve(maze, null);
    }

    @Override
    public SolverResult solve(Maze maze, SolveListener listener) {
        long startTime = System.currentTimeMillis();

        Cell start = maze.getStart();
        Cell end = maze.getEnd();
        Stack<Cell> stack = new Stack<>();
        Map<Cell, Cell> parent = new HashMap<>();
        Set<Cell> visited = new HashSet<>();

        stack.push(start);
        visited.add(start);
        parent.put(start, null);

        boolean found = false;

        while (!stack.isEmpty()) {
            Cell current = stack.pop();
            if (!notifyStep(listener, current, current, visited)) {
                return buildResult(parent, end, visited, startTime, false);
            }
            if (current.equals(end)) {
                found = true;
                break;
            }
            for (int[] move : MOVES) {
                int nr = current.getRow() + move[0];
                int nc = current.getCol() + move[1];
                if (!maze.isWalkable(nr, nc)) {
                    continue;
                }
                Cell neighbor = new Cell(nr, nc);
                if (visited.contains(neighbor)) {
                    continue;
                }
                visited.add(neighbor);
                parent.put(neighbor, current);
                stack.push(neighbor);
            }
        }

        return buildResult(parent, end, visited, startTime, found);
    }

    private SolverResult buildResult(Map<Cell, Cell> parent, Cell end, Set<Cell> visited,
                                     long startTime, boolean found) {
        List<Cell> path = found && end != null ? buildPath(parent, end) : Collections.emptyList();
        long timeMs = System.currentTimeMillis() - startTime;
        return new SolverResult(path, visited, getName(), timeMs, found && !path.isEmpty());
    }

    private boolean notifyStep(SolveListener listener, Cell cell, Cell current, Set<Cell> visited) {
        if (listener == null) {
            return true;
        }
        return listener.onStep(cell, current, Set.copyOf(visited));
    }

    private List<Cell> buildPath(Map<Cell, Cell> parent, Cell end) {
        List<Cell> path = new ArrayList<>();
        Cell current = end;
        while (current != null) {
            path.add(current);
            current = parent.get(current);
        }
        Collections.reverse(path);
        return path;
    }

    @Override
    public String getName() {
        return "DFS";
    }
}
