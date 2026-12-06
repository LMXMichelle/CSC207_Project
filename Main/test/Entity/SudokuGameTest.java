package Entity;

import org.junit.jupiter.api.Test;
import support.Puzzles;

import static org.junit.jupiter.api.Assertions.*;

class SudokuGameTest {
    private final SudokuGame game = Puzzles.game("easy");

    @Test
    void scoreTracksCorrectCellsAndMistakes() {
        game.updateCell(0, 0, 1);
        assertEquals(10, game.getScore());
        game.updateCell(0, 1, 9);
        assertEquals(5, game.getScore());
        game.updateCell(0, 1, 9);
        assertEquals(5, game.getScore());
        game.updateCell(0, 1, 2);
        assertEquals(15, game.getScore());
        assertTrue(game.isCompleted());
        game.updateCell(0, 0, 0);
        assertEquals(5, game.getScore());
        assertFalse(game.isCompleted());
    }

    @Test
    void scoreHasZeroFloorAndGivensCannotBeEdited() {
        game.updateCell(0, 0, 9);
        assertEquals(0, game.getScore());
        game.updateCell(0, 0, 1);
        game.updateCell(0, 2, 8);
        assertEquals(5, game.getScore());
        assertTrue(game.isCorrectInput(0, 2, 3));
        assertFalse(game.isCorrectInput(0, 2, 8));
        assertTrue(game.isCorrectInput(0, 1, 0));
    }

    @Test
    void savedGameIgnoresEdits() {
        game.updateCell(0, 0, 1);
        game.updateCell(0, 1, 2);
        game.markHistorySaved();
        game.updateCell(0, 0, 9);
        assertTrue(game.isHistorySaved());
        assertTrue(game.isCompleted());
        assertEquals(20, game.getScore());
    }

    @Test
    void rejectsInvalidCoordinatesAndDigit() {
        assertThrows(IllegalArgumentException.class, () -> game.updateCell(-1, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> game.updateCell(0, 9, 1));
        assertThrows(IllegalArgumentException.class, () -> game.updateCell(0, 0, 10));
    }

    @Test
    void rejectsMalformedGridMismatchedGivenAndInvalidSolution() {
        assertThrows(IllegalArgumentException.class,
                () -> new SudokuGame(new int[8][9], Puzzles.solution(), "easy"));
        int[][] board = Puzzles.solution();
        board[0][0] = 2;
        assertThrows(IllegalArgumentException.class,
                () -> new SudokuGame(board, Puzzles.solution(), "easy"));
        int[][] solution = Puzzles.solution();
        solution[0][0] = 2;
        assertThrows(IllegalArgumentException.class,
                () -> new SudokuGame(new int[9][9], solution, "easy"));
    }

    @Test
    void constructorAndGettersProtectBoardsFromMutation() {
        int[][] board = game.getInitialBoard();
        int[][] solution = Puzzles.solution();
        SudokuGame copy = new SudokuGame(board, solution, "easy");
        board[0][0] = 9;
        solution[0][0] = 9;
        copy.getInitialBoard()[0][0] = 8;
        copy.getSolution()[0][0] = 8;
        assertEquals(0, copy.getInitialBoard()[0][0]);
        assertEquals(1, copy.getSolution()[0][0]);
    }
}
