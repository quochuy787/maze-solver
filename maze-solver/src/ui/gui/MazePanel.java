package ui.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JPanel;

import maze.Cell;
import maze.Maze;
import solver.SolverResult;
import ui.gui.theme.AppTheme;

/**
 * Swing panel that draws a maze grid with optional solution overlay.
 */
public class MazePanel extends JPanel {

    private static final int CELL_SIZE = 24;
    private static final int CELL_GAP = 2;
    private static final int PADDING = 20;
    private static final int TITLE_HEIGHT = 32;

    private Maze maze;
    private Set<Cell> pathCells = Set.of();
    private Set<Cell> visitedOnly = Set.of();
    private Cell currentCell;
    private String title = "";

    /**
     * Creates an empty maze panel.
     */
    public MazePanel() {
        setOpaque(false);
    }

    /**
     * @param title label shown above the grid (e.g. "BFS")
     */
    public MazePanel(String title) {
        this();
        this.title = title;
    }

    /**
     * @param maze the maze to display
     */
    public void setMaze(Maze maze) {
        this.maze = maze;
        this.pathCells = Set.of();
        this.visitedOnly = Set.of();
        this.currentCell = null;
        updatePreferredSize();
        repaint();
    }

    /**
     * @param visited   all visited cells so far
     * @param current   active cell, or null
     * @param pathSoFar solution cells revealed so far
     */
    public void setExploration(Set<Cell> visited, Cell current, Set<Cell> pathSoFar) {
        this.currentCell = current;
        this.pathCells = pathSoFar != null ? new HashSet<>(pathSoFar) : Set.of();
        this.visitedOnly = new HashSet<>(visited != null ? visited : Set.of());
        this.visitedOnly.removeAll(pathCells);
        repaint();
    }

    /**
     * @param maze   the maze
     * @param result solver result
     */
    public void setMazeWithResult(Maze maze, SolverResult result) {
        this.maze = maze;
        if (result != null && result.isSolved()) {
            pathCells = new HashSet<>(result.getPath());
            visitedOnly = new HashSet<>(result.getVisited());
            visitedOnly.removeAll(pathCells);
        } else {
            pathCells = Set.of();
            visitedOnly = result != null ? new HashSet<>(result.getVisited()) : Set.of();
        }
        updatePreferredSize();
        repaint();
    }

    /**
     * Clears solution overlay.
     */
    public void clearOverlay() {
        pathCells = Set.of();
        visitedOnly = Set.of();
        currentCell = null;
        repaint();
    }

    /**
     * @param title panel title
     */
    public void setTitle(String title) {
        this.title = title;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(AppTheme.MAZE_CANVAS);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

        g2.setColor(AppTheme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

        if (title != null && !title.isEmpty()) {
            paintTitleBadge(g2);
        }

        if (maze == null) {
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(AppTheme.uiFont(AppTheme.SIZE_BODY));
            g2.drawString("Generate a maze to begin", PADDING, getHeight() / 2);
            g2.dispose();
            return;
        }

        int gridTop = hasTitle() ? TITLE_HEIGHT + 8 : PADDING;
        int offsetX = PADDING;
        int[][] grid = maze.getGrid();
        Cell start = maze.getStart();
        Cell end = maze.getEnd();
        int step = CELL_SIZE + CELL_GAP;

        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                Cell cell = new Cell(r, c);
                int x = offsetX + c * step;
                int y = gridTop + r * step;
                paintCell(g2, cell, r, c, grid, start, end, x, y);
            }
        }

        g2.dispose();
    }

    private void paintTitleBadge(Graphics2D g2) {
        g2.setFont(AppTheme.uiFontBold(13f));
        FontMetrics fm = g2.getFontMetrics();
        int badgeW = fm.stringWidth(title) + 24;
        int badgeH = 24;
        int x = PADDING;
        int y = 10;

        Color badgeColor = "BFS".equals(title) ? AppTheme.BFS_COLOR
                : "DFS".equals(title) ? AppTheme.DFS_COLOR : AppTheme.ACCENT;

        g2.setColor(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 50));
        g2.fillRoundRect(x, y, badgeW, badgeH, 12, 12);
        g2.setColor(badgeColor);
        g2.drawRoundRect(x, y, badgeW, badgeH, 12, 12);
        g2.setColor(AppTheme.TEXT);
        g2.drawString(title, x + 12, y + 16);
    }

    private void paintCell(Graphics2D g2, Cell cell, int r, int c, int[][] grid,
                           Cell start, Cell end, int x, int y) {
        Color fill = colorFor(cell, r, c, grid, start, end);
        int arc = 6;

        if (currentCell != null && cell.equals(currentCell)) {
            g2.setColor(new Color(AppTheme.MAZE_CURRENT.getRed(), AppTheme.MAZE_CURRENT.getGreen(),
                    AppTheme.MAZE_CURRENT.getBlue(), 80));
            g2.fillRoundRect(x - 2, y - 2, CELL_SIZE + 4, CELL_SIZE + 4, arc + 2, arc + 2);
        }

        g2.setColor(fill);
        g2.fillRoundRect(x, y, CELL_SIZE, CELL_SIZE, arc, arc);

        if (cell.equals(start) || cell.equals(end)) {
            g2.setColor(Color.WHITE);
            g2.setFont(AppTheme.uiFontBold(13f));
            String label = cell.equals(start) ? "S" : "E";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, x + (CELL_SIZE - fm.stringWidth(label)) / 2,
                    y + (CELL_SIZE + fm.getAscent()) / 2 - 2);
        }
    }

    private boolean hasTitle() {
        return title != null && !title.isEmpty();
    }

    private Color colorFor(Cell cell, int r, int c, int[][] grid, Cell start, Cell end) {
        if (start != null && cell.equals(start)) {
            return AppTheme.MAZE_START;
        }
        if (end != null && cell.equals(end)) {
            return AppTheme.MAZE_END;
        }
        if (currentCell != null && cell.equals(currentCell)) {
            return AppTheme.MAZE_CURRENT;
        }
        if (pathCells.contains(cell)) {
            return AppTheme.MAZE_SOLUTION;
        }
        if (visitedOnly.contains(cell)) {
            return AppTheme.MAZE_VISITED;
        }
        return grid[r][c] == 1 ? AppTheme.MAZE_WALL : AppTheme.MAZE_PATH;
    }

    private void updatePreferredSize() {
        if (maze == null) {
            setPreferredSize(new Dimension(360, 360));
            return;
        }
        int step = CELL_SIZE + CELL_GAP;
        int top = hasTitle() ? TITLE_HEIGHT + PADDING : PADDING;
        int w = maze.getCols() * step + PADDING * 2;
        int h = maze.getRows() * step + top + PADDING;
        setPreferredSize(new Dimension(w, h));
        revalidate();
    }
}
