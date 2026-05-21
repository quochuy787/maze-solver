# 🧩 Maze Solver

> Java Swing desktop app that generates random mazes and solves them with **BFS** and **DFS** — with real-time step-by-step animation.

![Java](https://img.shields.io/badge/Java-11%2B-orange?style=flat-square&logo=java)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-blue?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)

---

## 📸 Screenshots

| Generate | BFS Solve | BFS vs DFS Compare |
|---|---|---|
| ![Generate](https://github.com/quochuy787/maze-solver/blob/main/maze-solver/screenshots/generate.png) | ![BFS](https://github.com/quochuy787/maze-solver/blob/main/maze-solver/screenshots/screenshotsbfs.png) | ![Compare](https://github.com/quochuy787/maze-solver/blob/main/maze-solver/screenshots/screenshotscompare.png) |

---

## ✨ Features

- 🏗️ **Maze Generation** — Recursive backtracking (DFS-based carving). Guaranteed perfect, always-solvable maze
- 🔵 **BFS Solver** — Breadth-First Search with FIFO queue. Guarantees the **shortest path**
- 🟣 **DFS Solver** — Depth-First Search with LIFO stack. Finds a valid path, not necessarily shortest
- 🎬 **Live Animation** — Step-by-step visualization using `SwingWorker` + `SolveListener` callback
- 📊 **Compare Mode** — Run BFS and DFS side-by-side with stats (visited cells, path length, time)
- 🎨 **Dark Theme** — Custom `AppTheme`, `RoundedButton`, color-coded cell legend

---

## 🗂️ Project Structure

```
maze-solver/
├── maze/
│   ├── Cell.java               # (row, col) coordinate pair
│   └── Maze.java               # generate() via recursive backtracking
├── solver/
│   ├── Solver.java             # Interface: solve(maze, listener)
│   ├── BFSSolver.java          # Queue (FIFO) — shortest path guaranteed
│   ├── DFSSolver.java          # Stack (LIFO) — first path found
│   ├── SolveListener.java      # onStep() callback per cell explored
│   └── SolverResult.java       # path · visited · timeMs · solved
├── ui/
│   └── MazeController.java     # UI-agnostic logic: generate, solve, validate
└── ui/gui/
    ├── MazeSolverFrame.java     # Main JFrame — sidebar + canvas + stats
    ├── MazePanel.java           # paintComponent() — renders grid & overlays
    ├── MazeAnimator.java        # SwingWorker animation with cancel support
    └── theme/
        ├── AppTheme.java        # Color palette, fonts, UIManager overrides
        ├── RoundedButton.java   # Custom JButton with hover & pressed states
        └── LegendItem.java      # Color swatch dot + label row component
```

---

## 🚀 How to Run

**Requirements:** Java 11+ · No external dependencies

### Linux / macOS
```bash
chmod +x run.sh
./run.sh
```

### Windows (PowerShell)
```powershell
javac -encoding UTF-8 -d out src/maze/*.java src/solver/*.java src/ui/*.java src/ui/gui/*.java src/ui/gui/theme/*.java src/Main.java
java -cp out Main
```

---

## 🎮 GUI Controls

| Button | Action |
|--------|--------|
| **New Maze** | Generate a new random maze |
| **Solve BFS** | Animate BFS exploration → highlight shortest path |
| **Solve DFS** | Animate DFS exploration → highlight first path found |
| **Compare** | Run BFS then DFS side-by-side |
| **Stop** | Cancel current animation |
| **Speed (ms)** | Step delay — higher = slower animation |

---

## 🔍 Algorithms

### BFS — Breadth-First Search
- Uses a **Queue (FIFO)** — explores level by level
- **Guarantees shortest path** in unweighted grids
- Data structures: `LinkedList`, `HashMap` (parent), `HashSet` (visited)

### DFS — Depth-First Search
- Uses a **Stack (LIFO)** — dives deep before backtracking
- Finds *a* valid path, **not necessarily shortest**
- Data structures: `Stack`, `HashMap` (parent), `HashSet` (visited)

### Maze Generation — Recursive Backtracking
- Starts at `(1,1)`, carves passages by stepping 2 cells at a time
- Shuffles neighbors randomly → unique maze every time
- Guarantees a **perfect maze** (exactly one path between any two cells)

---

## 🎨 Color Legend

| Color | Meaning |
|-------|---------|
| 🟫 Dark | Wall |
| ⬛ Gray | Open path |
| 🟩 Green | Start (S) |
| 🟥 Red | End (E) |
| 🟨 Yellow | Visited cells |
| 🩷 Pink | Current cell |
| 🟦 Blue | Solution path |

---

## 📄 License

MIT — free to use and modify.
