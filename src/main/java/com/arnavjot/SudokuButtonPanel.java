package com.arnavjot;

import javax.swing.*;
import java.awt.*;

public class SudokuButtonPanel extends JPanel {

    private final SudokuBoardPanel boardPanel;
    private final SudokuGenerator generator = new SudokuGenerator();
    private final JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());
    public SudokuButtonPanel(SudokuBoardPanel boardPanel) {
        this.boardPanel = boardPanel;
        setLayout(new GridLayout(1, 5, 5, 5));

        JButton solveButton = new JButton("Solve");
        JButton resetButton = new JButton("Reset");
        JButton clearButton = new JButton("Clear");
        JButton randomButton = new JButton("New Puzzle");

        solveButton.addActionListener(e -> solveSudoku());
        resetButton.addActionListener(e -> resetBoard());
        clearButton.addActionListener(e -> clearBoard());
        randomButton.addActionListener(e -> generateRandomPuzzle());

        add(solveButton);
        add(resetButton);
        add(clearButton);
        add(difficultyBox);
        add(randomButton);
    }

    private void solveSudoku() {
        int[][] board = new int[9][9];
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                String text = boardPanel.getGridCellValue(row,col);
                board[row][col] = text.isEmpty() ? 0 : Integer.parseInt(text);
            }
        }

        if (!SudokuSolver.isValidBoard(board)) {
            JOptionPane.showMessageDialog(this, "Some digits repeat in a row, column or box.", "Invalid board", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SudokuSolver solver = new SudokuSolver();
        if (solver.solveSudoku(board)) {
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    boardPanel.setGridCellValue(row, col, String.valueOf(board[row][col]));
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "No solution exists!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetBoard() {
        int[][] initialPuzzle = boardPanel.getInitialPuzzle();

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (initialPuzzle[row][col] != 0) {
                    boardPanel.setGridCellValue(row, col, String.valueOf(initialPuzzle[row][col]));
                    boardPanel.setGridCellEditable(row, col, false);
                    boardPanel.setGridCellBackground(row, col, Color.LIGHT_GRAY);
                } else {
                    boardPanel.setGridCellValue(row, col, "");
                    boardPanel.setGridCellEditable(row, col, true);
                    boardPanel.setGridCellBackground(row, col, Color.WHITE);
                }
            }
        }
    }

    private void clearBoard() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                boardPanel.setGridCellValue(row, col, "");
                boardPanel.setGridCellEditable(row, col, true);
                boardPanel.setGridCellBackground(row, col, Color.WHITE);
            }
        }
    }

    private void generateRandomPuzzle() {
        clearBoard();
        int[][] chosenPuzzle = generator.generate((Difficulty) difficultyBox.getSelectedItem()).givens();
        int[][] initialPuzzle = boardPanel.getInitialPuzzle();

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                initialPuzzle[row][col] = chosenPuzzle[row][col];
            }
        }

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int value = initialPuzzle[row][col];
                if (value != 0) {
                    boardPanel.setGridCellValue(row, col, String.valueOf(value));
                    boardPanel.setGridCellEditable(row, col, false);
                    boardPanel.setGridCellBackground(row, col, Color.LIGHT_GRAY);
                } else {
                    boardPanel.setGridCellValue(row, col, "");
                    boardPanel.setGridCellEditable(row, col, true);
                    boardPanel.setGridCellBackground(row, col, Color.WHITE);
                }
            }
        }
    }
}
