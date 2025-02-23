package com.arnavjot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.*;

import static org.junit.jupiter.api.Assertions.*;

/** Drives the panels directly (no window), so it runs headless in CI. */
class SudokuGuiTest {
    SudokuBoardPanel board;
    SudokuButtonPanel buttons;

    @BeforeEach
    void setUp() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            board = new SudokuBoardPanel();
            buttons = new SudokuButtonPanel(board);
            board.loadPuzzle(SudokuSolverTest.CLASSIC);
        });
    }

    /** Runs on the Swing thread and waits for any follow-up work (colour refresh) to finish. */
    void onEdt(Runnable r) throws Exception {
        SwingUtilities.invokeAndWait(r);
        SwingUtilities.invokeAndWait(() -> { });
    }

    @Test
    void givensAreLockedAndGrey() {
        assertFalse(board.cell(0, 0).isEditable());          // the 5 in the corner
        assertEquals(SudokuBoardPanel.GIVEN_BG, board.cell(0, 0).getBackground());
        assertTrue(board.cell(0, 2).isEditable());
    }

    @Test
    void solveFillsTheGridInBlue() throws Exception {
        onEdt(buttons::solveSudoku);
        assertArrayEquals(SudokuSolverTest.CLASSIC_SOLUTION, board.readBoard());
        assertEquals(SudokuBoardPanel.SOLVED_FG, board.cell(0, 2).getForeground());
        assertEquals(SudokuBoardPanel.USER_FG, board.cell(0, 0).getForeground());
    }

    @Test
    void clashingDigitTurnsRed() throws Exception {
        onEdt(() -> board.cell(0, 2).setText("5"));            // row 0 already has a 5
        assertEquals(SudokuBoardPanel.CONFLICT_BG, board.cell(0, 2).getBackground());
        assertEquals(SudokuBoardPanel.CONFLICT_BG, board.cell(0, 0).getBackground());
        onEdt(() -> board.cell(0, 2).setText(""));
        assertEquals(SudokuBoardPanel.EMPTY_BG, board.cell(0, 2).getBackground());
    }

    @Test
    void checkCountsWrongDigits() throws Exception {
        onEdt(() -> board.cell(0, 2).setText("1"));            // no clash, but the answer is 4
        onEdt(buttons::checkBoard);
        assertEquals("1 digit is wrong (in red).", buttons.statusText());
        assertEquals(SudokuBoardPanel.CONFLICT_BG, board.cell(0, 2).getBackground());

        onEdt(() -> board.cell(0, 2).setText("4"));
        onEdt(buttons::checkBoard);
        assertTrue(buttons.statusText().startsWith("All correct so far."));
    }

    @Test
    void hintFillsOneCorrectCell() throws Exception {
        int emptyBefore = countEmpty(board.readBoard());
        onEdt(buttons::giveHint);
        int[][] after = board.readBoard();
        assertEquals(emptyBefore - 1, countEmpty(after));
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (after[r][c] != 0) assertEquals(SudokuSolverTest.CLASSIC_SOLUTION[r][c], after[r][c]);
    }

    @Test
    void resetRemovesTypedDigits() throws Exception {
        onEdt(() -> board.cell(0, 2).setText("4"));
        onEdt(buttons::resetBoard);
        assertArrayEquals(SudokuSolverTest.CLASSIC, board.readBoard());
    }

    @Test
    void newPuzzleLoadsAUniquePuzzle() throws Exception {
        onEdt(buttons::newPuzzle);
        assertEquals(1, new SudokuSolver().countSolutions(board.readBoard(), 2));
    }

    @Test
    void cellsOnlyAcceptOneDigit() throws Exception {
        JTextField cell = board.cell(0, 2);
        onEdt(() -> cell.replaceSelection("a"));
        assertEquals("", cell.getText());
        onEdt(() -> cell.replaceSelection("0"));
        assertEquals("", cell.getText());
        onEdt(() -> cell.replaceSelection("7"));
        onEdt(() -> cell.replaceSelection("3"));                // replaces, not "73"
        assertEquals("3", cell.getText());
    }

    static int countEmpty(int[][] b) {
        int n = 0;
        for (int[] row : b) for (int d : row) if (d == 0) n++;
        return n;
    }
}
