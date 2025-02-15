package com.arnavjot;

import javax.swing.*;
import java.awt.*;
import javax.swing.text.*;

public class SudokuBoardPanel extends JPanel {
    private final JTextField[][] gridCells;
    private final int[][] initialPuzzle;

    public SudokuBoardPanel() {
        setLayout(new GridLayout(9, 9));
        gridCells = new JTextField[9][9];
        initialPuzzle = new int[9][9];

        initializeGrid();
        setupSamplePuzzle();
    }

    private void initializeGrid() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                gridCells[row][col] = new JTextField();
                gridCells[row][col].setHorizontalAlignment(JTextField.CENTER);
                gridCells[row][col].setFont(new Font("Arial", Font.BOLD, 20));
                ((AbstractDocument) gridCells[row][col].getDocument()).setDocumentFilter(new DigitFilter());

                int top = (row % 3 == 0) ? 3 : 1;
                int left = (col % 3 == 0) ? 3 : 1;
                int bottom = (row == 8) ? 3 : 1;
                int right = (col == 8) ? 3 : 1;

                gridCells[row][col].setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK));
                add(gridCells[row][col]);
            }
        }
    }

    private void setupSamplePuzzle() {
        int[][] samplePuzzle = {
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

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                initialPuzzle[row][col] = samplePuzzle[row][col];

                if (samplePuzzle[row][col] != 0) {
                    gridCells[row][col].setText(String.valueOf(samplePuzzle[row][col]));
                    gridCells[row][col].setEditable(false);
                    gridCells[row][col].setBackground(Color.LIGHT_GRAY);
                }
            }
        }
    }


    public JTextField[][] getGridCells() {
        return gridCells;
    }

    public int[][] getInitialPuzzle() {
        return initialPuzzle;
    }

    static class DigitFilter extends DocumentFilter {
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            if (string.matches("[1-9]")) super.insertString(fb, offset, string, attr);
        }
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            if (text.matches("[1-9]?")) super.replace(fb, offset, length, text, attrs);
        }
    }

    public void setGridCellValue(int row, int col, String value) {
        gridCells[row][col].setText(value);
    }
    public void setGridCellEditable(int row, int col, boolean editable) {
        gridCells[row][col].setEditable(editable);
    }
    public void setGridCellBackground(int row, int col, Color color) {
        gridCells[row][col].setBackground(color);
    }

    public String getGridCellValue(int row, int col) {
        return gridCells[row][col].getText();
    }
}
