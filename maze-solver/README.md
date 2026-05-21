# Maze Solver

Desktop **graphical application** (Java Swing) that demonstrates pathfinding in randomly generated mazes using **BFS** and **DFS**.

> **Note:** The app uses a **GUI only** — no terminal menu. All interaction is through the desktop window (buttons, maze view, statistics panel).

## Requirements

- **Java 11+** with a desktop display
- **Standard library only** (no external JARs)

## Project structure

```
maze-solver/
├── src/
│   ├── Main.java           # Launches GUI
│   ├── maze/               # Maze grid & generation
│   ├── solver/             # BFS, DFS, SolverResult
│   └── ui/                 # Controller + Swing GUI + theme
├── run.sh                  # Compile & run (Linux / Git Bash)
├── .gitignore
└── README.md
```

## How to run

### Windows (PowerShell)

```powershell
cd maze-solver
javac -encoding UTF-8 -d out src/maze/*.java src/solver/*.java src/ui/*.java src/ui/gui/*.java src/ui/gui/theme/*.java src/Main.java
java -cp out Main
```

### Linux / macOS / Git Bash

```bash
chmod +x run.sh
./run.sh
```

A window opens: sidebar controls, maze canvas, and statistics.

## GUI overview

| Area | Purpose |
|------|---------|
| **Header** | Title and description |
| **Sidebar** | Maze size, animation speed, buttons, legend |
| **Center** | Maze grid (single or BFS \| DFS compare) |
| **Statistics** | Cells visited, path length, time |

| Control | Action |
|---------|--------|
| **New Maze** | Generate maze (recursive backtracking) |
| **Solve BFS** | Animated search + shortest path |
| **Solve DFS** | Animated search + DFS path |
| **Compare** | Animate BFS then DFS side by side |
| **Speed (ms)** | Delay per step (default 120; higher = slower) |
| **Stop** | Cancel animation |

**Animation:** yellow = visited, orange = current, blue = solution path.

## Algorithms

| Algorithm | Structure | Path |
|-----------|-----------|------|
| **BFS** | `Queue` (FIFO) | Shortest path in unweighted grid |
| **DFS** | `Stack` (LIFO) | Some path (often longer) |
| **Maze gen** | `Stack` + recursive backtracking | Carves passages (step 2) |

## Git

The `.gitignore` excludes `out/` and `*.class`. Commit source only; rebuild with `javac` locally.

## License

Educational demo — free to use and modify.
