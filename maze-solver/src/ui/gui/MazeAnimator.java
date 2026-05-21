package ui.gui;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import maze.Cell;
import maze.Maze;
import solver.SolveListener;
import solver.Solver;
import solver.SolverResult;

/**
 * Runs maze solving with step-by-step Swing animation.
 */
public class MazeAnimator {

    /**
     * Default delay between animation frames in milliseconds.
     */
    public static final int DEFAULT_DELAY_MS = 120;
    public static final int MIN_DELAY_MS = 20;
    public static final int MAX_DELAY_MS = 500;

    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    /**
     * Requests cancellation of the current animation.
     */
    public void cancel() {
        cancelled.set(true);
    }

    /**
     * Resets the cancel flag before a new animation.
     */
    public void reset() {
        cancelled.set(false);
    }

    /**
     * Animates a solve on the given panel, then reveals the final path.
     *
     * @param maze       the maze
     * @param panel      panel to update
     * @param solver     BFS or DFS solver
     * @param delayMs    milliseconds between frames
     * @param onFinished called on EDT with the solve result when animation completes
     */
    public void animate(Maze maze, MazePanel panel, Solver solver, int delayMs,
                        Consumer<SolverResult> onFinished) {
        reset();
        panel.setMaze(maze);
        panel.clearOverlay();

        SwingWorker<SolverResult, ExplorationStep> worker = new SwingWorker<>() {
            @Override
            protected SolverResult doInBackground() throws InterruptedException {
                SolveListener listener = (cell, current, visited) -> {
                    if (cancelled.get()) {
                        return false;
                    }
                    publish(new ExplorationStep(visited, current));
                    try {
                        Thread.sleep(delayMs);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return false;
                    }
                    return !cancelled.get();
                };
                return solver.solve(maze, listener);
            }

            @Override
            protected void process(List<ExplorationStep> chunks) {
                for (ExplorationStep step : chunks) {
                    panel.setExploration(step.visited(), step.current(), Set.of());
                }
            }

            @Override
            protected void done() {
                try {
                    SolverResult result = get();
                    if (cancelled.get()) {
                        finish(onFinished, result);
                        return;
                    }
                    animatePath(maze, panel, result, delayMs, onFinished);
                } catch (Exception ex) {
                    finish(onFinished, null);
                }
            }
        };
        worker.execute();
    }

    private void animatePath(Maze maze, MazePanel panel, SolverResult result, int delayMs,
                             Consumer<SolverResult> onDone) {
        if (cancelled.get() || !result.isSolved()) {
            panel.setMazeWithResult(maze, result);
            finish(onDone, result);
            return;
        }

        List<Cell> path = result.getPath();
        Set<Cell> visited = new HashSet<>(result.getVisited());
        visited.removeAll(path);

        if (path.isEmpty()) {
            panel.setMazeWithResult(maze, result);
            finish(onDone, result);
            return;
        }

        SwingWorker<Void, Set<Cell>> pathWorker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws InterruptedException {
                Set<Cell> pathSoFar = new HashSet<>();
                for (Cell cell : path) {
                    if (cancelled.get()) {
                        return null;
                    }
                    pathSoFar.add(cell);
                    publish(Set.copyOf(pathSoFar));
                    Thread.sleep(delayMs);
                }
                return null;
            }

            @Override
            protected void process(List<Set<Cell>> chunks) {
                Set<Cell> pathSoFar = chunks.get(chunks.size() - 1);
                panel.setExploration(result.getVisited(), null, pathSoFar);
            }

            @Override
            protected void done() {
                panel.setMazeWithResult(maze, result);
                finish(onDone, result);
            }
        };
        pathWorker.execute();
    }

    private void finish(Consumer<SolverResult> onFinished, SolverResult result) {
        if (onFinished != null) {
            onFinished.accept(result);
        }
    }

    private static final class ExplorationStep {
        private final Set<Cell> visited;
        private final Cell current;

        ExplorationStep(Set<Cell> visited, Cell current) {
            this.visited = visited;
            this.current = current;
        }

        Set<Cell> visited() {
            return visited;
        }

        Cell current() {
            return current;
        }
    }
}
