package com.arnavjot;

import javax.swing.*;
import java.awt.*;

public class SudokuGUI extends JFrame {

    public SudokuGUI() {
        setTitle("Sudoku Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        SudokuBoardPanel boardPanel = new SudokuBoardPanel();
        boardPanel.setPreferredSize(new Dimension(540, 540));
        SudokuButtonPanel buttonPanel = new SudokuButtonPanel(boardPanel);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(boardPanel, BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);
        setContentPane(content);

        buttonPanel.newPuzzle();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        // Swing must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(SudokuGUI::new);
    }
}
