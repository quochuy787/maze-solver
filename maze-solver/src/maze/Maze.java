package maze;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Stack;

/**
 * Maze representation with generation via recursive backtracking (DFS-based carving).
 */
public class Maze {

    private static final int WALL = 1;
    private static final int PATH = 0;
    private static final int[][] DIRECTIONS = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};

    private final int[][] grid;
    private final int rows;
    private final int cols;
    private Cell start;
    private Cell end;
    private final Random random;

    /**
     * Creates a maze of the given size (must be odd and at least 5).
     *
     * @param size width and height of the square grid
     * @throws IllegalArgumentException if size is invalid
     */
    public Maze(int size) {
        validateSize(size);
        this.rows = size;
        this.cols = size;
        this.grid = new int[rows][cols];
        this.random = new Random();
    }

    /**
     * Generates the maze using recursive backtracking with a stack for backtracking.
     */
    public void generate() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = WALL;
            }
        }

        Stack<int[]> stack = new Stack<>();
        int startRow = 1;
        int startCol = 1;
        grid[startRow][startCol] = PATH;
        stack.push(new int[]{startRow, startCol});

        while (!stack.isEmpty()) {
            int[] current = stack.peek();
            int r = current[0];
            int c = current[1];

            List<int[]> neighbors = getUnvisitedNeighbors(r, c);
            if (!neighbors.isEmpty()) {
                Collections.shuffle(neighbors, random);
                int[] next = neighbors.get(0);
                int nr = next[0];
                int nc = next[1];
                grid[r + (nr - r) / 2][c + (nc - c) / 2] = PATH;
                grid[nr][nc] = PATH;
                stack.push(new int[]{nr, nc});
            } else {
                stack.pop();
            }
        }

        start = new Cell(1, 0);
        end = new Cell(rows - 2, cols - 1);
        grid[start.getRow()][start.getCol()] = PATH;
        grid[end.getRow()][end.getCol()] = PATH;
    }

    private List<int[]> getUnvisitedNeighbors(int r, int c) {
        List<int[]> neighbors = new ArrayList<>();
        for (int[] dir : DIRECTIONS) {
            int nr = r + dir[0];
            int nc = c + dir[1];
            if (isInBounds(nr, nc) && grid[nr][nc] == WALL) {
                neighbors.add(new int[]{nr, nc});
            }
        }
        return neighbors;
    }

    private boolean isInBounds(int r, int c) {
        return r > 0 && r < rows - 1 && c > 0 && c < cols - 1;
    }

    private static void validateSize(int size) {
        if (size < 5 || size % 2 == 0) {
            throw new IllegalArgumentException(
                    "Maze size must be an odd number and at least 5 (got " + size + ")");
        }
    }

    /**
     * @param r row index
     * @param c column index
     * @return true if the cell is in bounds and walkable (path, not wall)
     */
    public boolean isWalkable(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols && grid[r][c] == PATH;
    }

    /**
     * @return copy of the internal grid (0 = path, 1 = wall)
     */
    public int[][] getGrid() {
        int[][] copy = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            System.arraycopy(grid[r], 0, copy[r], 0, cols);
        }
        return copy;
    }

    /**
     * @return start cell (entrance)
     */
    public Cell getStart() {
        return start;
    }

    /**
     * @return end cell (exit)
     */
    public Cell getEnd() {
        return end;
    }

    /**
     * @return number of rows
     */
    public int getRows() {
        return rows;
    }

    /**
     * @return number of columns
     */
    public int getCols() {
        return cols;
    }
}
