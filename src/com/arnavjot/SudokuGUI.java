package com.arnavjot;

import javax.swing.*;
import java.awt.*;

public class SudokuGUI extends JFrame {

    public SudokuGUI() {
        setTitle("Sudoku Solver");
        setSize(650, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        SudokuBoardPanel boardPanel = new SudokuBoardPanel();
        SudokuButtonPanel buttonPanel = new SudokuButtonPanel(boardPanel);

        add(boardPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    public static void main(String[] args) {
        new SudokuGUI();
    }
}
