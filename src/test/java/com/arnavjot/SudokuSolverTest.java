package com.arnavjot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SudokuSolverTest {

    static final int[][] CLASSIC = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    static final int[][] CLASSIC_SOLUTION = {
            {5, 3, 4, 6, 7, 8, 9, 1, 2},
            {6, 7, 2, 1, 9, 5, 3, 4, 8},
            {1, 9, 8, 3, 4, 2, 5, 6, 7},
            {8, 5, 9, 7, 6, 1, 4, 2, 3},
            {4, 2, 6, 8, 5, 3, 7, 9, 1},
            {7, 1, 3, 9, 2, 4, 8, 5, 6},
            {9, 6, 1, 5, 3, 7, 2, 8, 4},
            {2, 8, 7, 4, 1, 9, 6, 3, 5},
            {3, 4, 5, 2, 8, 6, 1, 7, 9}
    };

    static int[][] copy(int[][] b) {
        int[][] c = new int[9][];
        for (int i = 0; i < 9; i++) c[i] = b[i].clone();
        return c;
    }

    /** Every row, column and 3x3 box holds 1..9 exactly once. */
    static boolean isCompleteAndValid(int[][] b) {
        for (int i = 0; i < 9; i++) {
            boolean[] row = new boolean[10], col = new boolean[10], box = new boolean[10];
            for (int j = 0; j < 9; j++) {
                int r = b[i][j], c = b[j][i];
                int x = b[i / 3 * 3 + j / 3][i % 3 * 3 + j % 3];
                if (r < 1 || r > 9 || row[r]) return false;
                if (c < 1 || c > 9 || col[c]) return false;
                if (x < 1 || x > 9 || box[x]) return false;
                row[r] = col[c] = box[x] = true;
            }
        }
        return true;
    }

    @Test
    void solvesTheClassicPuzzle() {
        int[][] board = copy(CLASSIC);
        assertTrue(new SudokuSolver().solveSudoku(board));
        assertArrayEquals(CLASSIC_SOLUTION, board);
    }

    @Test
    void keepsTheGivenDigits() {
        int[][] board = copy(CLASSIC);
        new SudokuSolver().solveSudoku(board);
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (CLASSIC[r][c] != 0) assertEquals(CLASSIC[r][c], board[r][c]);
    }

    @Test
    void fillsAnEmptyBoard() {
        int[][] board = new int[9][9];
        assertTrue(new SudokuSolver().solveSudoku(board));
        assertTrue(isCompleteAndValid(board));
    }

    @Test
    void leavesASolvedBoardAsItIs() {
        int[][] board = copy(CLASSIC_SOLUTION);
        assertTrue(new SudokuSolver().solveSudoku(board));
        assertArrayEquals(CLASSIC_SOLUTION, board);
    }

    @Test
    void reportsAnUnsolvablePuzzle() {
        // Row 0 needs a 9 in its last cell, but column 8 already has a 9.
        int[][] board = new int[9][9];
        for (int c = 0; c < 8; c++) board[0][c] = c + 1;
        board[5][8] = 9;
        assertFalse(new SudokuSolver().solveSudoku(board));
    }
}
