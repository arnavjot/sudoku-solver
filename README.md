# Sudoku Solver (Java)

[![CI](https://github.com/arnavjot/sudoku-solver/actions/workflows/ci.yml/badge.svg)](https://github.com/arnavjot/sudoku-solver/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white) ![Swing](https://img.shields.io/badge/GUI-Swing-5382A1) ![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white) ![JUnit 5](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white) ![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?logo=githubactions&logoColor=white)

A Sudoku game and solver in Java Swing. It makes new puzzles that always have exactly one solution, shows clashing digits in red as you type, gives hints, checks your answers, and solves any valid puzzle, including ones made to beat brute force, in milliseconds.

## Screenshots

<p>
  <img src="docs/screenshots/new-puzzle.png" width="270" alt="A new Hard puzzle with 26 givens">
  <img src="docs/screenshots/clash.png" width="270" alt="Two 5s in the same row shown in red">
  <img src="docs/screenshots/solved.png" width="270" alt="The solved grid, with the solver's digits in blue">
</p>

A new Hard puzzle (26 givens) · a clash shown in red as it's typed · solved (the solver's digits are in blue, your own in black).

## Features

- **New puzzles at three levels:** Easy (40 givens), Medium (32) and Hard (26). Every puzzle has exactly one solution.
- **Live clash check:** a digit that repeats in its row, column or 3×3 box turns red at once.
- **Hint:** fills in the empty cell with the fewest possible digits (the one a person would solve next).
- **Check:** compares your digits with the real solution, marks wrong ones red and says how many cells are left.
- **Solve:** fills the rest in blue. If the digits on the board clash, or lead to no solution, it says so instead of failing silently.
- **Clear:** gives an empty grid, so you can type in a puzzle from a newspaper or another app and solve it.
- **Reset**, arrow-key movement between cells, and input that only accepts one digit from 1 to 9.

## How the solver works

It is a backtracking search: put a digit in an empty cell, carry on, and undo it if it leads to a dead end. Two changes make it much faster than trying 1 to 9 in every cell from left to right:

1. **Bitmasks.** Each row, column and box keeps a 9-bit number of the digits it already uses. The digits allowed in a cell are `~(row | col | box)`, so checking a digit is one bit operation instead of reading 27 cells.
2. **Fewest candidates first.** At each step it fills the empty cell with the fewest allowed digits. A cell with one option is a forced move; a cell with zero means this path is dead, so it backs up at once instead of filling more cells first.

Before searching, it checks the board: digits outside 1 to 9, or a digit repeated in a row, column or box, return "no solution" straight away.

Timed with a small benchmark (best of 5 runs each):

| Puzzle | Old solver (1 to 9 in order) | New solver |
|---|---|---|
| Classic newspaper puzzle | ~1 ms | 0.05 ms |
| "AI Escargot" (a famous hard one) | 0.9 ms | 0.2 ms |
| A puzzle made to defeat brute force (its answer's first row is 987654321) | **5.3 s** | **7 ms** |

## How puzzles are generated

1. **A random full grid.** The three 3×3 boxes on the diagonal share no row or column, so each is filled with a shuffled 1 to 9. The solver then fills in the rest.
2. **Remove digits, keeping one solution.** Visit the 81 cells in random order and blank each one. Then count solutions, stopping at 2: if there is still exactly one, keep the blank; otherwise put the digit back. Stop when the difficulty's number of givens is reached.

A Hard puzzle takes about 1 ms. In 500 runs, 491 reached exactly 26 givens; the rest stopped at 27 or 28 because no more digits could go without allowing a second solution.

## Run it

You need JDK 17 or later and Maven.

```bash
git clone https://github.com/arnavjot/sudoku-solver.git
cd sudoku-solver
mvn package
java -jar target/sudoku-solver-1.0.jar
```

Or open the folder in IntelliJ IDEA (it picks up `pom.xml`) and run `SudokuGUI`.

## Tests

```bash
mvn test
```

42 JUnit 5 tests, run on every push by GitHub Actions:

- **Solver (15):** the known answer to a classic puzzle; an empty board; puzzles with no solution are left unchanged; clashing or out-of-range digits are rejected; AI Escargot and the brute-force puzzle finish within a time limit; solution counting; clash detection.
- **Generator (19):** every level gives exactly one solution, the givens match the stored solution, Easy and Medium hit their targets, the same seed gives the same puzzle.
- **GUI (8):** drives the real Swing panels with no window open (headless): solve, hint, check, reset, red clashes and the one-digit input filter.

## Code

```
src/main/java/com/arnavjot/
  SudokuSolver.java       backtracking with bitmasks + fewest-candidates-first, solution counting, clash check
  SudokuGenerator.java    random full grid, then remove digits while the solution stays unique
  Difficulty.java         Easy / Medium / Hard and their number of givens
  SudokuBoardPanel.java   the 9×9 grid: colours, input filter, arrow keys
  SudokuButtonPanel.java  New Puzzle, Hint, Check, Solve, Reset, Clear and the status line
  SudokuGUI.java          the window (entry point)
src/test/java/com/arnavjot/
  SudokuSolverTest.java, SudokuGeneratorTest.java, SudokuGuiTest.java
```

The solver and generator have no Swing code, so they are tested on their own and could be reused in a web or Android app.
