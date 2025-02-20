package com.arnavjot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Makes new puzzles that always have exactly one solution.
 *
 * 1. Build a random full grid: fill the three diagonal 3x3 boxes with shuffled
 *    digits (they share no row or column, so they can't clash), then let the
 *    solver fill in the rest.
 * 2. Visit the cells in random order and blank each one, but only keep the
 *    blank if the puzzle still has a single solution (countSolutions(.., 2) == 1);
 *    otherwise put the digit back. Stop at the difficulty's target.
 */
public class SudokuGenerator {
    private final Random random;
    private final SudokuSolver solver = new SudokuSolver();

    public SudokuGenerator() {
        this(new Random());
    }

    /** Pass a seeded Random to get the same puzzles every time (used in tests). */
    public SudokuGenerator(Random random) {
        this.random = random;
    }

    public Puzzle generate(Difficulty difficulty) {
        int[][] solution = randomFullGrid();
        int[][] puzzle = SudokuSolver.copyOf(solution);

        List<Integer> cells = new ArrayList<>();
        for (int i = 0; i < 81; i++) cells.add(i);
        Collections.shuffle(cells, random);

        int givens = 81;
        for (int cell : cells) {
            if (givens <= difficulty.targetGivens) break;
            int r = cell / 9, c = cell % 9;
            int digit = puzzle[r][c];
            puzzle[r][c] = 0;
            if (solver.countSolutions(puzzle, 2) == 1) {
                givens--;
            } else {
                puzzle[r][c] = digit;            // removing it would allow a second solution
            }
        }
        return new Puzzle(puzzle, solution, difficulty, givens);
    }

    private int[][] randomFullGrid() {
        int[][] grid = new int[9][9];
        for (int box = 0; box < 9; box += 4) {   // boxes 0, 4 and 8
            List<Integer> digits = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9));
            Collections.shuffle(digits, random);
            int r0 = box / 3 * 3, c0 = box % 3 * 3;
            for (int i = 0; i < 9; i++) grid[r0 + i / 3][c0 + i % 3] = digits.get(i);
        }
        if (!solver.solveSudoku(grid)) throw new IllegalStateException("diagonal boxes always have a solution");
        return grid;
    }

    /** A generated puzzle and its one solution. */
    public record Puzzle(int[][] givens, int[][] solution, Difficulty difficulty, int givenCount) {
    }
}
