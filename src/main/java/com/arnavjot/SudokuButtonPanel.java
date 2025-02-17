package com.arnavjot;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class SudokuButtonPanel extends JPanel {

    private final SudokuBoardPanel boardPanel;
    public SudokuButtonPanel(SudokuBoardPanel boardPanel) {
        this.boardPanel = boardPanel;
        setLayout(new GridLayout(1, 4, 5, 5));

        JButton solveButton = new JButton("Solve");
        JButton resetButton = new JButton("Reset");
        JButton clearButton = new JButton("Clear");
        JButton randomButton = new JButton("Random Puzzle");

        solveButton.addActionListener(e -> solveSudoku());
        resetButton.addActionListener(e -> resetBoard());
        clearButton.addActionListener(e -> clearBoard());
        randomButton.addActionListener(e -> generateRandomPuzzle());

        add(solveButton);
        add(resetButton);
        add(clearButton);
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

    private static final int[][][] RANDOM_PUZZLES = {
            {
                    {5, 3, 0, 0, 7, 0, 0, 0, 0},
                    {6, 0, 0, 1, 9, 5, 0, 0, 0},
                    {0, 9, 8, 0, 0, 0, 0, 6, 0},
                    {8, 0, 0, 0, 6, 0, 0, 0, 3},
                    {4, 0, 0, 8, 0, 3, 0, 0, 1},
                    {7, 0, 0, 0, 2, 0, 0, 0, 6},
                    {0, 6, 0, 0, 0, 0, 2, 8, 0},
                    {0, 0, 0, 4, 1, 9, 0, 0, 5},
                    {0, 0, 0, 0, 8, 0, 0, 7, 9}
            },
            {
                    {0, 0, 6, 0, 0, 0, 0, 0, 1},
                    {0, 7, 0, 0, 6, 0, 0, 5, 0},
                    {8, 0, 0, 1, 0, 3, 2, 0, 0},
                    {0, 0, 5, 0, 4, 0, 8, 0, 0},
                    {0, 4, 0, 7, 0, 2, 0, 9, 0},
                    {0, 0, 8, 0, 1, 0, 7, 0, 0},
                    {0, 0, 1, 2, 0, 5, 0, 0, 3},
                    {0, 6, 0, 0, 7, 0, 0, 8, 0},
                    {2, 0, 0, 0, 0, 0, 4, 0, 0}
            },
            {
                    {1, 0, 0, 0, 8, 0, 0, 0, 9},
                    {0, 5, 0, 6, 0, 1, 0, 2, 0},
                    {0, 0, 0, 5, 0, 3, 0, 0, 0},
                    {0, 9, 6, 1, 0, 4, 8, 3, 0},
                    {3, 0, 0, 0, 6, 0, 0, 0, 5},
                    {0, 1, 5, 9, 0, 8, 4, 6, 0},
                    {0, 0, 0, 7, 0, 5, 0, 0, 0},
                    {0, 8, 0, 3, 0, 9, 0, 7, 0},
                    {5, 0, 0, 0, 1, 0, 0, 0, 3}
            },
            {
                    {0, 7, 5, 0, 0, 0, 0, 0, 0},
                    {0, 2, 3, 0, 0, 0, 0, 0, 0},
                    {8, 0, 0, 0, 0, 0, 0, 0, 0},
                    {5, 0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 4, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0, 3},
                    {9, 0, 0, 4, 0, 0, 0, 0, 7},
                    {0, 6, 0, 0, 7, 0, 5, 8, 0},
                    {7, 0, 0, 0, 1, 0, 3, 9, 0}
            }
    };

    static int[][][] builtInPuzzles() {
        return RANDOM_PUZZLES;
    }

    private void generateRandomPuzzle() {
        clearBoard();
        Random rand = new Random();
        int index = rand.nextInt(RANDOM_PUZZLES.length);
        int[][] chosenPuzzle = RANDOM_PUZZLES[index];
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
