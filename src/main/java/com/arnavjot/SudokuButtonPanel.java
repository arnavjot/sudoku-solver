package com.arnavjot;

import javax.swing.*;
import java.awt.*;

/** The controls under the grid: new puzzle, solve, hint, check, reset and clear. */
public class SudokuButtonPanel extends JPanel {

    private final SudokuBoardPanel boardPanel;
    private final SudokuGenerator generator = new SudokuGenerator();
    private final JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);

    public SudokuButtonPanel(SudokuBoardPanel boardPanel) {
        this.boardPanel = boardPanel;
        setLayout(new BorderLayout(0, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        difficultyBox.setSelectedItem(Difficulty.MEDIUM);
        JPanel buttons = new JPanel(new GridLayout(2, 4, 6, 6));
        buttons.add(difficultyBox);
        buttons.add(button("New Puzzle", this::newPuzzle));
        buttons.add(button("Reset", this::resetBoard));
        buttons.add(button("Clear", this::clearBoard));
        buttons.add(button("Hint", this::giveHint));
        buttons.add(button("Check", this::checkBoard));
        buttons.add(button("Solve", this::solveSudoku));
        buttons.add(new JLabel());

        add(buttons, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        boardPanel.setOnChange(this::updateStatus);
    }

    private static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    void newPuzzle() {
        Difficulty difficulty = (Difficulty) difficultyBox.getSelectedItem();
        boardPanel.loadPuzzle(generator.generate(difficulty).givens());
    }

    void resetBoard() {
        boardPanel.reset();
    }

    /** Empties the grid so you can type in a puzzle from a newspaper or app and solve it. */
    void clearBoard() {
        boardPanel.loadPuzzle(new int[9][9]);
    }

    void solveSudoku() {
        int[][] board = boardPanel.readBoard();
        if (!SudokuSolver.isValidBoard(board)) {
            message("Some digits repeat in a row, column or box (shown in red).");
            return;
        }
        int[][] solved = SudokuSolver.copyOf(board);
        if (!new SudokuSolver().solveSudoku(solved)) {
            message("No solution exists from here. Try Check to find the wrong digits, or Reset.");
            return;
        }
        for (int row = 0; row < 9; row++)
            for (int col = 0; col < 9; col++)
                if (board[row][col] == 0) boardPanel.showSolvedDigit(row, col, solved[row][col]);
    }

    /** Fills one empty cell: the one with the fewest options, which is the easiest to reason about. */
    void giveHint() {
        int[][] solution = solution();
        if (solution == null) return;
        int[][] board = boardPanel.readBoard();
        int bestRow = -1, bestCol = -1, fewest = 10;
        for (int row = 0; row < 9; row++)
            for (int col = 0; col < 9; col++) {
                if (board[row][col] != 0) continue;
                int options = 0;
                for (int d = 1; d <= 9; d++) {
                    board[row][col] = d;
                    if (!SudokuSolver.findConflicts(board)[row][col]) options++;
                }
                board[row][col] = 0;
                if (options < fewest) { fewest = options; bestRow = row; bestCol = col; }
            }
        if (bestRow < 0) {
            message("The grid is already full. Press Check.");
            return;
        }
        boardPanel.showSolvedDigit(bestRow, bestCol, solution[bestRow][bestCol]);
        boardPanel.cell(bestRow, bestCol).requestFocusInWindow();
    }

    /** Compares your digits with the real solution and marks wrong ones red. */
    void checkBoard() {
        int[][] solution = solution();
        if (solution == null) return;
        int[][] board = boardPanel.readBoard();
        boolean[][] wrong = new boolean[9][9];
        int wrongCount = 0, empty = 0;
        for (int row = 0; row < 9; row++)
            for (int col = 0; col < 9; col++) {
                if (board[row][col] == 0) empty++;
                else if (board[row][col] != solution[row][col]) { wrong[row][col] = true; wrongCount++; }
            }
        boardPanel.markWrong(wrong);
        if (wrongCount > 0) status.setText(wrongCount + (wrongCount == 1 ? " digit is" : " digits are") + " wrong (in red).");
        else if (empty > 0) status.setText("All correct so far. " + empty + " cells to go.");
        else status.setText("Solved! Well done.");
    }

    /**
     * The solution of the puzzle on screen. For a generated puzzle it comes from the givens alone,
     * so a wrong digit you typed can't change it; for a puzzle you typed in, from the whole grid.
     */
    private int[][] solution() {
        int[][] base = boardPanel.getInitialPuzzle();
        boolean hasGivens = false;
        for (int[] row : base) for (int d : row) hasGivens |= d != 0;
        if (!hasGivens) base = boardPanel.readBoard();
        if (!SudokuSolver.isValidBoard(base)) {
            message("Some digits repeat in a row, column or box (shown in red).");
            return null;
        }
        if (!new SudokuSolver().solveSudoku(base)) {
            message("This puzzle has no solution.");
            return null;
        }
        return base;
    }

    private void updateStatus() {
        int[][] board = boardPanel.readBoard();
        int filled = 0;
        for (int[] row : board) for (int d : row) if (d != 0) filled++;
        status.setText(filled + " / 81 filled");
    }

    String statusText() {
        return status.getText();
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text, "Sudoku", JOptionPane.INFORMATION_MESSAGE);
    }
}
