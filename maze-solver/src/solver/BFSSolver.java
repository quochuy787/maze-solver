package solver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import maze.Cell;
import maze.Maze;

/**
 * Breadth-first search solver; finds a shortest path in unweighted grids.
 */
public class BFSSolver implements Solver {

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
        Queue<Cell> queue = new LinkedList<>();
        Map<Cell, Cell> parent = new HashMap<>();
        Set<Cell> visited = new HashSet<>();

        queue.offer(start);
        visited.add(start);
        parent.put(start, null);

        if (!notifyStep(listener, start, start, visited)) {
            return buildResult(parent, end, visited, startTime, false);
        }

        boolean found = false;

        while (!queue.isEmpty()) {
            Cell current = queue.poll();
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
                queue.offer(neighbor);
                if (!notifyStep(listener, neighbor, neighbor, visited)) {
                    return buildResult(parent, end, visited, startTime, false);
                }
            }
        }

        if (!found && end != null && visited.contains(end)) {
            found = true;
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
        return "BFS";
    }
}
