package com.arnavjot;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SudokuGeneratorTest {

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void generatedPuzzleHasExactlyOneSolution(Difficulty difficulty) {
        SudokuGenerator.Puzzle p = new SudokuGenerator(new Random(42)).generate(difficulty);
        assertEquals(1, new SudokuSolver().countSolutions(p.givens(), 2));
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void solvingThePuzzleGivesTheStoredSolution(Difficulty difficulty) {
        SudokuGenerator.Puzzle p = new SudokuGenerator(new Random(7)).generate(difficulty);
        int[][] board = SudokuSolver.copyOf(p.givens());
        assertTrue(new SudokuSolver().solveSudoku(board));
        assertArrayEquals(p.solution(), board);
        assertTrue(SudokuSolverTest.isCompleteAndValid(p.solution()));
    }

    @Test
    void givensAreTakenFromTheSolution() {
        SudokuGenerator.Puzzle p = new SudokuGenerator(new Random(1)).generate(Difficulty.MEDIUM);
        int count = 0;
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (p.givens()[r][c] != 0) {
                    assertEquals(p.solution()[r][c], p.givens()[r][c]);
                    count++;
                }
        assertEquals(p.givenCount(), count);
    }

    @RepeatedTest(10)
    void easyAndMediumHitTheirTargetAndHardIsClose() {
        SudokuGenerator g = new SudokuGenerator();
        assertEquals(Difficulty.EASY.targetGivens, g.generate(Difficulty.EASY).givenCount());
        assertEquals(Difficulty.MEDIUM.targetGivens, g.generate(Difficulty.MEDIUM).givenCount());
        // Some grids can't lose 55 digits and stay unique, so hard may stop a few above 26.
        int hard = g.generate(Difficulty.HARD).givenCount();
        assertTrue(hard >= Difficulty.HARD.targetGivens && hard <= 32, "hard had " + hard + " givens");
    }

    @Test
    void sameSeedGivesTheSamePuzzle() {
        int[][] a = new SudokuGenerator(new Random(99)).generate(Difficulty.HARD).givens();
        int[][] b = new SudokuGenerator(new Random(99)).generate(Difficulty.HARD).givens();
        assertArrayEquals(a, b);
    }

    @Test
    void differentSeedsGiveDifferentPuzzles() {
        int[][] a = new SudokuGenerator(new Random(1)).generate(Difficulty.EASY).solution();
        int[][] b = new SudokuGenerator(new Random(2)).generate(Difficulty.EASY).solution();
        assertFalse(java.util.Arrays.deepEquals(a, b));
    }
}
