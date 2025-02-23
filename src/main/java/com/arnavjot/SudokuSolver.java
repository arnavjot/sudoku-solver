package com.arnavjot;

/**
 * Backtracking Sudoku solver.
 *
 * Two things make it much faster than trying 1..9 in every empty cell in order:
 * 1. Bitmasks: for each row, column and 3x3 box we keep a 9-bit mask of the
 *    digits already used, so "can 7 go here?" is one AND instead of 27 reads.
 * 2. Fewest candidates first (MRV): at each step we fill the empty cell with
 *    the fewest legal digits. A cell with 0 candidates means a dead end, so we
 *    back up at once; a cell with 1 candidate is a forced move.
 */
public class SudokuSolver {
    private static final int ALL = 0x1FF; // bits 0..8 = digits 1..9

    private final int[] rows = new int[9];
    private final int[] cols = new int[9];
    private final int[] boxes = new int[9];
    private int[][] grid;
    private long steps;

    /** Solves the board in place. Returns false (board unchanged) if it has no solution. */
    public boolean solveSudoku(int[][] board) {
        // A failed search undoes every move it made, so the board comes back unchanged.
        return load(board) && search();
    }

    /**
     * Counts solutions, stopping once {@code limit} are found.
     * countSolutions(b, 2) == 1 means the puzzle has exactly one solution.
     */
    public int countSolutions(int[][] board, int limit) {
        int[][] copy = copyOf(board);
        if (!load(copy)) return 0;
        return count(limit);
    }

    /** True if every given digit is 0..9 and no row, column or box repeats a digit. */
    public static boolean isValidBoard(int[][] board) {
        return new SudokuSolver().load(copyOf(board));
    }

    /**
     * Marks every filled cell whose digit also appears elsewhere in its row, column or box.
     * The GUI uses this to colour clashing cells red while the user types.
     */
    public static boolean[][] findConflicts(int[][] board) {
        boolean[][] conflict = new boolean[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                int d = board[r][c];
                if (d == 0) continue;
                for (int i = 0; i < 9; i++) {
                    int br = r / 3 * 3 + i / 3, bc = c / 3 * 3 + i % 3;
                    if ((i != c && board[r][i] == d) || (i != r && board[i][c] == d)
                            || ((br != r || bc != c) && board[br][bc] == d)) {
                        conflict[r][c] = true;
                        break;
                    }
                }
            }
        }
        return conflict;
    }

    /** Number of guesses the last call made (useful for comparing puzzle difficulty). */
    public long getSteps() {
        return steps;
    }

    private boolean load(int[][] board) {
        if (board == null || board.length != 9) throw new IllegalArgumentException("board must be 9x9");
        grid = board;
        steps = 0;
        java.util.Arrays.fill(rows, 0);
        java.util.Arrays.fill(cols, 0);
        java.util.Arrays.fill(boxes, 0);
        for (int r = 0; r < 9; r++) {
            if (board[r] == null || board[r].length != 9) throw new IllegalArgumentException("board must be 9x9");
            for (int c = 0; c < 9; c++) {
                int d = board[r][c];
                if (d == 0) continue;
                if (d < 0 || d > 9) return false;
                int bit = 1 << (d - 1);
                int b = box(r, c);
                if ((rows[r] & bit) != 0 || (cols[c] & bit) != 0 || (boxes[b] & bit) != 0) return false;
                rows[r] |= bit;
                cols[c] |= bit;
                boxes[b] |= bit;
            }
        }
        return true;
    }

    private boolean search() {
        int[] cell = pickCell();
        if (cell == null) return true;          // no empty cells: solved
        int r = cell[0], c = cell[1], free = cell[2];
        while (free != 0) {
            int bit = free & -free;             // lowest candidate
            free ^= bit;
            place(r, c, bit);
            steps++;
            if (search()) return true;
            remove(r, c, bit);
        }
        return false;
    }

    private int count(int limit) {
        int[] cell = pickCell();
        if (cell == null) return 1;
        int r = cell[0], c = cell[1], free = cell[2], found = 0;
        while (free != 0 && found < limit) {
            int bit = free & -free;
            free ^= bit;
            place(r, c, bit);
            steps++;
            found += count(limit - found);
            remove(r, c, bit);
        }
        return found;
    }

    /** The empty cell with the fewest candidates, as {row, col, candidateMask}; null if none is empty. */
    private int[] pickCell() {
        int bestR = -1, bestC = -1, bestFree = 0, bestCount = 10;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (grid[r][c] != 0) continue;
                int free = ALL & ~(rows[r] | cols[c] | boxes[box(r, c)]);
                int n = Integer.bitCount(free);
                if (n < bestCount) {
                    bestR = r; bestC = c; bestFree = free; bestCount = n;
                    if (n == 0) return new int[]{r, c, 0}; // dead end
                }
            }
        }
        return bestR < 0 ? null : new int[]{bestR, bestC, bestFree};
    }

    private void place(int r, int c, int bit) {
        grid[r][c] = Integer.numberOfTrailingZeros(bit) + 1;
        rows[r] |= bit;
        cols[c] |= bit;
        boxes[box(r, c)] |= bit;
    }

    private void remove(int r, int c, int bit) {
        grid[r][c] = 0;
        rows[r] &= ~bit;
        cols[c] &= ~bit;
        boxes[box(r, c)] &= ~bit;
    }

    private static int box(int r, int c) {
        return r / 3 * 3 + c / 3;
    }

    static int[][] copyOf(int[][] board) {
        int[][] copy = new int[board.length][];
        for (int i = 0; i < board.length; i++) copy[i] = board[i] == null ? null : board[i].clone();
        return copy;
    }
}
