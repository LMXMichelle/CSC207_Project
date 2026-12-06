package UseCase.NewGame;

import Entity.SudokuGame;

/** Provides the view layer with the puzzle and its difficulty. The solution stays in GameStore. */
public final class NewGameOutputData {
    private final int[][] board;
    private final String difficulty;

    public NewGameOutputData(int[][] board, String difficulty) {
        this.board = SudokuGame.copy(board);
        this.difficulty = difficulty;
    }

    public int[][] getBoard() {
        return SudokuGame.copy(board);
    }

    public String getDifficulty() {
        return difficulty;
    }
}
