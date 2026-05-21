package ui.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import solver.Solver;
import solver.SolverResult;
import ui.MazeController;
import ui.gui.theme.AppTheme;
import ui.gui.theme.LegendItem;
import ui.gui.theme.RoundedButton;

/**
 * Main window for the Maze Solver graphical application.
 */
public class MazeSolverFrame extends JFrame {

    private final MazeController controller = new MazeController();
    private final MazeAnimator animator = new MazeAnimator();

    private final MazePanel singlePanel = new MazePanel();
    private final MazePanel bfsPanel = new MazePanel("BFS");
    private final MazePanel dfsPanel = new MazePanel("DFS");
    private final JPanel viewCard = new JPanel(new CardLayout());
    private final JTextArea statsArea = new JTextArea(5, 32);

    private final JSpinner sizeSpinner;
    private final JSpinner speedSpinner;

    private final RoundedButton newBtn;
    private final RoundedButton bfsBtn;
    private final RoundedButton dfsBtn;
    private final RoundedButton compareBtn;
    private final RoundedButton stopBtn;

    /**
     * Builds and shows the main frame on the Event Dispatch Thread.
     */
    public static void launch() {
        AppTheme.install();
        SwingUtilities.invokeLater(() -> {
            MazeSolverFrame frame = new MazeSolverFrame();
            frame.setVisible(true);
        });
    }

    /**
     * Creates the maze solver window.
     */
    public MazeSolverFrame() {
        super("Maze Solver");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.BG);

        sizeSpinner = createSpinner(new SpinnerNumberModel(
                MazeController.DEFAULT_SIZE,
                MazeController.MIN_SIZE,
                MazeController.MAX_SIZE,
                2));
        speedSpinner = createSpinner(new SpinnerNumberModel(
                MazeAnimator.DEFAULT_DELAY_MS,
                MazeAnimator.MIN_DELAY_MS,
                MazeAnimator.MAX_DELAY_MS,
                10));

        newBtn = styledButton("New Maze", AppTheme.ACCENT, AppTheme.ACCENT_HOVER);
        bfsBtn = styledButton("Solve BFS", AppTheme.BFS_COLOR, AppTheme.BFS_COLOR.brighter());
        dfsBtn = styledButton("Solve DFS", AppTheme.DFS_COLOR, AppTheme.DFS_COLOR.brighter());
        compareBtn = styledButton("Compare", AppTheme.SURFACE_ELEVATED, AppTheme.BORDER);
        compareBtn.setColors(new Color(71, 75, 95), new Color(90, 95, 118));
        compareBtn.setForeground(AppTheme.TEXT);
        stopBtn = styledButton("Stop", AppTheme.DANGER, new Color(248, 113, 113));
        stopBtn.setEnabled(false);
        stopBtn.setPreferredSize(new Dimension(148, 40));

        newBtn.addActionListener(e -> generateMaze());
        bfsBtn.addActionListener(e -> runAnimatedSolve(controller.getBfsSolver(), singlePanel, "BFS"));
        dfsBtn.addActionListener(e -> runAnimatedSolve(controller.getDfsSolver(), singlePanel, "DFS"));
        compareBtn.addActionListener(e -> runCompareAnimated());
        stopBtn.addActionListener(e -> animator.cancel());

        setLayout(new BorderLayout(0, 0));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);

        generateMaze();
    }

    private RoundedButton styledButton(String text, Color base, Color hover) {
        RoundedButton btn = new RoundedButton(text);
        btn.setColors(base, hover);
        btn.setPreferredSize(new Dimension(168, 40));
        return btn;
    }

    private JSpinner createSpinner(SpinnerNumberModel model) {
        JSpinner spinner = new JSpinner(model);
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
        editor.getTextField().setBackground(AppTheme.SURFACE_ELEVATED);
        editor.getTextField().setForeground(AppTheme.TEXT);
        editor.getTextField().setCaretColor(AppTheme.ACCENT);
        editor.getTextField().setFont(AppTheme.uiFont(AppTheme.SIZE_CONTROL));
        editor.getTextField().setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        spinner.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER, 1, true));
        spinner.setPreferredSize(new Dimension(80, 38));
        return spinner;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.SURFACE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(AppTheme.ACCENT);
                g2.fillRect(0, getHeight() - 2, getWidth(), 2);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("Maze Solver");
        title.setFont(AppTheme.uiFontBold(AppTheme.SIZE_TITLE));
        title.setForeground(AppTheme.TEXT);

        JLabel subtitle = new JLabel("Visualize BFS & DFS pathfinding with step-by-step animation");
        subtitle.setFont(AppTheme.uiFont(AppTheme.SIZE_SUBTITLE));
        subtitle.setForeground(AppTheme.TEXT_MUTED);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);

        header.add(titles, BorderLayout.WEST);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(8, 16, 16, 16));
        body.add(buildSidebar(), BorderLayout.WEST);
        body.add(buildMazeArea(), BorderLayout.CENTER);
        body.add(buildStatsSidebar(), BorderLayout.EAST);
        return body;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(200, 0));

        side.add(wrapCard(buildSettingsCard(), null));
        side.add(Box.createVerticalStrut(12));
        side.add(wrapCard(buildActionsCard(), null));
        side.add(Box.createVerticalStrut(12));
        side.add(wrapCard(buildLegendCard(), "Legend"));
        side.add(Box.createVerticalGlue());

        return side;
    }

    private JPanel buildSettingsCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(label("Maze size"), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(sizeSpinner, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(label("Speed (ms)"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(speedSpinner, gbc);
        return card;
    }

    private JPanel buildActionsCard() {
        JPanel card = new JPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        addButton(card, newBtn);
        addButton(card, bfsBtn);
        addButton(card, dfsBtn);
        addButton(card, compareBtn);
        addButton(card, stopBtn);
        return card;
    }

    private void addButton(JPanel parent, RoundedButton btn) {
        parent.add(btn);
        parent.add(Box.createVerticalStrut(8));
    }

    private JPanel buildLegendCard() {
        JPanel card = new JPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(new LegendItem(AppTheme.MAZE_WALL, "Wall"));
        card.add(Box.createVerticalStrut(6));
        card.add(new LegendItem(AppTheme.MAZE_START, "Start"));
        card.add(Box.createVerticalStrut(6));
        card.add(new LegendItem(AppTheme.MAZE_END, "End"));
        card.add(Box.createVerticalStrut(6));
        card.add(new LegendItem(AppTheme.MAZE_CURRENT, "Current"));
        card.add(Box.createVerticalStrut(6));
        card.add(new LegendItem(AppTheme.MAZE_SOLUTION, "Path"));
        card.add(Box.createVerticalStrut(6));
        card.add(new LegendItem(AppTheme.MAZE_VISITED, "Visited"));
        return card;
    }

    private JPanel buildMazeArea() {
        JPanel singleWrap = new JPanel(new BorderLayout());
        singleWrap.setOpaque(false);
        singleWrap.add(wrapScroll(singlePanel), BorderLayout.CENTER);

        JPanel compareWrap = new JPanel(new GridLayout(1, 2, 12, 0));
        compareWrap.setOpaque(false);
        compareWrap.add(wrapScroll(bfsPanel));
        compareWrap.add(wrapScroll(dfsPanel));

        viewCard.setOpaque(false);
        viewCard.add(singleWrap, "single");
        viewCard.add(compareWrap, "compare");

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(viewCard, BorderLayout.CENTER);
        return center;
    }

    private JScrollPane wrapScroll(MazePanel panel) {
        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel buildStatsSidebar() {
        statsArea.setEditable(false);
        statsArea.setOpaque(false);
        statsArea.setFont(AppTheme.uiFont(AppTheme.SIZE_STATS));
        statsArea.setForeground(AppTheme.TEXT);
        statsArea.setLineWrap(true);
        statsArea.setWrapStyleWord(true);
        statsArea.setBorder(new EmptyBorder(6, 6, 6, 6));

        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.add(statsArea, BorderLayout.CENTER);

        JPanel east = wrapCard(card, "Statistics");
        east.setPreferredSize(new Dimension(280, 0));
        return east;
    }

    private JPanel wrapCard(JPanel content, String title) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(AppTheme.cardBorder(title));
        wrapper.setBackground(AppTheme.SURFACE);
        wrapper.setOpaque(true);
        content.setBorder(new EmptyBorder(4, 4, 4, 4));
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel label(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(AppTheme.TEXT_MUTED);
        lbl.setFont(AppTheme.uiFontBold(AppTheme.SIZE_SMALL));
        return lbl;
    }

    private void showSingleView() {
        ((CardLayout) viewCard.getLayout()).show(viewCard, "single");
    }

    private void showCompareView() {
        ((CardLayout) viewCard.getLayout()).show(viewCard, "compare");
    }

    private int readSize() {
        int size = (Integer) sizeSpinner.getValue();
        if (MazeController.validateSize(size) != null) {
            size = MazeController.normalizeSize(size);
            sizeSpinner.setValue(size);
        }
        return size;
    }

    private int readDelay() {
        return (Integer) speedSpinner.getValue();
    }

    private void setControlsEnabled(boolean enabled) {
        newBtn.setEnabled(enabled);
        bfsBtn.setEnabled(enabled);
        dfsBtn.setEnabled(enabled);
        compareBtn.setEnabled(enabled);
        sizeSpinner.setEnabled(enabled);
        speedSpinner.setEnabled(enabled);
        stopBtn.setEnabled(!enabled);
    }

    private void generateMaze() {
        animator.cancel();
        int size = readSize();
        controller.generate(size);
        showSingleView();
        singlePanel.setMaze(controller.getMaze());
        setControlsEnabled(true);
        setStats("New " + size + "×" + size + " maze ready.\n\n"
                + "Pick BFS or DFS to watch the algorithm explore cell by cell, "
                + "then trace the final path.\n\n"
                + "Higher Speed (ms) = slower animation.");
    }

    private void runAnimatedSolve(Solver solver, MazePanel panel, String name) {
        if (!ensureMaze()) {
            return;
        }
        showSingleView();
        setControlsEnabled(false);
        setStats("Running " + name + "…\n\nExploring the maze step by step.");

        int delay = readDelay();
        animator.animate(controller.getMaze(), panel, solver, delay, result -> {
            setControlsEnabled(true);
            if (result != null) {
                onSolveFinished(result, name);
            } else {
                setStats("Animation stopped.");
            }
        });
    }

    private void runCompareAnimated() {
        if (!ensureMaze()) {
            return;
        }
        showCompareView();
        setControlsEnabled(false);
        setStats("Animating BFS, then DFS…\n");

        int delay = readDelay();
        bfsPanel.setMaze(controller.getMaze());
        dfsPanel.setMaze(controller.getMaze());

        animator.animate(controller.getMaze(), bfsPanel, controller.getBfsSolver(), delay, bfs -> {
            if (bfs == null) {
                setControlsEnabled(true);
                setStats("Animation stopped.");
                return;
            }
            final SolverResult bfsResult = bfs;
            animator.animate(controller.getMaze(), dfsPanel, controller.getDfsSolver(), delay, dfs -> {
                setControlsEnabled(true);
                if (dfs != null) {
                    setStats(buildComparisonText(bfsResult, dfs));
                } else {
                    setStats("Animation stopped.");
                }
            });
        });
    }

    private void onSolveFinished(SolverResult result, String name) {
        if (!result.isSolved()) {
            JOptionPane.showMessageDialog(this,
                    "No path found from start to end.\nTry generating a new maze.",
                    "No Path",
                    JOptionPane.WARNING_MESSAGE);
            setStats(result.getSummary());
            return;
        }
        setStats(result.getSummary() + "\n\n" + name + ": "
                + (name.equals("BFS") ? "shortest path in unweighted grids."
                : "path may be longer than BFS."));
    }

    private String buildComparisonText(SolverResult bfs, SolverResult dfs) {
        StringBuilder sb = new StringBuilder();
        sb.append("BFS  vs  DFS\n");
        sb.append("────────────────\n\n");
        sb.append(String.format("%-14s %6s %6s%n", "", "BFS", "DFS"));
        sb.append(String.format("%-14s %6d %6d%n", "Visited", bfs.getVisited().size(), dfs.getVisited().size()));
        sb.append(String.format("%-14s %6s %6s%n", "Path length",
                bfs.isSolved() ? String.valueOf(bfs.getPath().size()) : "—",
                dfs.isSolved() ? String.valueOf(dfs.getPath().size()) : "—"));
        sb.append(String.format("%-14s %6d %6d%n", "Time (ms)", bfs.getTimeMs(), dfs.getTimeMs()));
        sb.append(String.format("%-14s %6s %6s%n", "Solved",
                bfs.isSolved() ? "Yes" : "No", dfs.isSolved() ? "Yes" : "No"));
        sb.append("\nBFS → shortest path\nDFS → often fewer layers, longer route");
        if (bfs.isSolved() && dfs.isSolved() && dfs.getPath().size() > bfs.getPath().size()) {
            sb.append("\n\nΔ path: +").append(dfs.getPath().size() - bfs.getPath().size()).append(" cells (DFS)");
        }
        return sb.toString();
    }

    private boolean ensureMaze() {
        if (!controller.hasMaze()) {
            JOptionPane.showMessageDialog(this, "Generate a maze first.", "No Maze",
                    JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return true;
    }

    private void setStats(String text) {
        statsArea.setText(text);
        statsArea.setCaretPosition(0);
    }
}
