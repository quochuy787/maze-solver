package maze;

import java.util.Objects;

/**
 * Represents a single cell position in the maze grid.
 */
public class Cell {

    private final int row;
    private final int col;

    /**
     * Creates a cell at the given coordinates.
     *
     * @param row row index (0-based)
     * @param col column index (0-based)
     */
    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * @return row index
     */
    public int getRow() {
        return row;
    }

    /**
     * @return column index
     */
    public int getCol() {
        return col;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Cell cell = (Cell) o;
        return row == cell.row && col == cell.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
