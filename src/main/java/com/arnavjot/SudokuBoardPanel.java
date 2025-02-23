package com.arnavjot;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/** The 9x9 grid of text fields. Givens are grey and locked; clashing digits turn red as you type. */
public class SudokuBoardPanel extends JPanel {
    static final Color GIVEN_BG = new Color(0xE3E3E3);
    static final Color EMPTY_BG = Color.WHITE;
    static final Color CONFLICT_BG = new Color(0xF8B4B4);
    static final Color USER_FG = Color.BLACK;
    static final Color SOLVED_FG = new Color(0x1E5BC6);

    private final JTextField[][] gridCells = new JTextField[9][9];
    private final int[][] initialPuzzle = new int[9][9];
    private Runnable onChange = () -> { };
    private boolean loading;

    public SudokuBoardPanel() {
        setLayout(new GridLayout(9, 9));
        initializeGrid();
    }

    private void initializeGrid() {
        DocumentListener listener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { changed(); }
            public void removeUpdate(DocumentEvent e) { changed(); }
            public void changedUpdate(DocumentEvent e) { }
        };
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                JTextField cell = new JTextField();
                cell.setHorizontalAlignment(JTextField.CENTER);
                cell.setFont(new Font("SansSerif", Font.BOLD, 24));
                ((AbstractDocument) cell.getDocument()).setDocumentFilter(new DigitFilter());
                cell.getDocument().addDocumentListener(listener);
                cell.addKeyListener(arrowKeys(row, col));

                int top = (row % 3 == 0) ? 3 : 1;
                int left = (col % 3 == 0) ? 3 : 1;
                int bottom = (row == 8) ? 3 : 1;
                int right = (col == 8) ? 3 : 1;
                cell.setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, Color.DARK_GRAY));

                gridCells[row][col] = cell;
                add(cell);
            }
        }
    }

    /** Arrow keys move between cells, so you don't need the mouse. */
    private KeyAdapter arrowKeys(int row, int col) {
        return new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int r = row, c = col;
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP -> r = (r + 8) % 9;
                    case KeyEvent.VK_DOWN -> r = (r + 1) % 9;
                    case KeyEvent.VK_LEFT -> c = (c + 8) % 9;
                    case KeyEvent.VK_RIGHT -> c = (c + 1) % 9;
                    default -> { return; }
                }
                gridCells[r][c].requestFocusInWindow();
            }
        };
    }

    private void changed() {
        if (loading) return;
        // Colours can't change inside a document event, so do it right after.
        SwingUtilities.invokeLater(() -> {
            refreshColours();
            onChange.run();
        });
    }

    /** Called after every edit (used to update the status line). */
    public void setOnChange(Runnable onChange) {
        this.onChange = onChange;
    }

    /** Shows a new puzzle: non-zero digits become locked givens. Pass an empty board for a blank grid. */
    public void loadPuzzle(int[][] givens) {
        loading = true;
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int d = givens[row][col];
                initialPuzzle[row][col] = d;
                JTextField cell = gridCells[row][col];
                cell.setText(d == 0 ? "" : String.valueOf(d));
                cell.setEditable(d == 0);
                cell.setForeground(USER_FG);
            }
        }
        loading = false;
        refreshColours();
        onChange.run();
    }

    /** Puts the puzzle's givens back and removes everything the user typed. */
    public void reset() {
        loadPuzzle(SudokuSolver.copyOf(initialPuzzle));
    }

    /** The current grid as numbers, 0 for empty. */
    public int[][] readBoard() {
        int[][] board = new int[9][9];
        for (int row = 0; row < 9; row++)
            for (int col = 0; col < 9; col++) {
                String text = gridCells[row][col].getText();
                board[row][col] = text.isEmpty() ? 0 : Integer.parseInt(text);
            }
        return board;
    }

    /** Fills a cell the solver (or a hint) worked out, in blue so it stands apart from your own digits. */
    public void showSolvedDigit(int row, int col, int digit) {
        JTextField cell = gridCells[row][col];
        cell.setForeground(SOLVED_FG);
        cell.setText(String.valueOf(digit));
    }

    /** Red for digits that clash with another digit, grey for givens, white otherwise. */
    public void refreshColours() {
        boolean[][] conflicts = SudokuSolver.findConflicts(readBoard());
        for (int row = 0; row < 9; row++)
            for (int col = 0; col < 9; col++)
                gridCells[row][col].setBackground(conflicts[row][col] ? CONFLICT_BG
                        : initialPuzzle[row][col] != 0 ? GIVEN_BG : EMPTY_BG);
    }

    /** Marks the given cells red (used by Check for digits that don't match the solution). */
    public void markWrong(boolean[][] wrong) {
        for (int row = 0; row < 9; row++)
            for (int col = 0; col < 9; col++)
                if (wrong[row][col]) gridCells[row][col].setBackground(CONFLICT_BG);
    }

    public int[][] getInitialPuzzle() {
        return SudokuSolver.copyOf(initialPuzzle);
    }

    JTextField cell(int row, int col) {
        return gridCells[row][col];
    }

    /** Only lets a single digit 1-9 into a cell. */
    static class DigitFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            if (string.matches("[1-9]") && fb.getDocument().getLength() == 0) super.insertString(fb, offset, string, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            if (text == null || text.isEmpty()) {
                super.replace(fb, offset, length, text, attrs);
            } else if (text.matches("[1-9]")) {
                // Typing into a filled cell replaces its digit instead of being ignored.
                super.replace(fb, 0, fb.getDocument().getLength(), text, attrs);
            }
        }
    }
}
