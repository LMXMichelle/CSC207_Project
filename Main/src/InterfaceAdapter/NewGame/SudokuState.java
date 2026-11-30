package InterfaceAdapter.NewGame;

import Entity.SudokuGame;

public final class SudokuState {
    private final int[][] board;
    private final long gameVersion;
    private final String difficulty;
    private String message;
    private final boolean loading, hasGame;
    private final boolean[][] incorrect;
    private int score;
    private boolean completed;

    public SudokuState(
            int[][] board,
            String difficulty,
            String message,
            boolean loading,
            boolean hasGame,
            long gameVersion) {
        this.gameVersion = gameVersion;
        this.board = SudokuGame.copy(board);
        this.difficulty = difficulty;
        this.message = message;
        this.loading = loading;
        this.hasGame = hasGame;
        this.incorrect = new boolean[9][9];
    }

    SudokuState withStatus(String message, boolean loading) {
        SudokuState next = new SudokuState(board, difficulty, message, loading, hasGame, gameVersion);
        next.score = score;
        next.completed = completed;
        for (int row = 0; row < incorrect.length; row++) {
            System.arraycopy(incorrect[row], 0, next.incorrect[row], 0, incorrect[row].length);
        }
        return next;
    }

    public long getGameVersion() {
        return gameVersion;
    }

    public int[][] getBoard() {
        return SudokuGame.copy(board);
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getMessage() {
        return message;
    }

    public boolean isLoading() {
        return loading;
    }

    public boolean hasGame() {
        return hasGame;
    }

    public boolean isIncorrect(int row, int column) {
        return incorrect[row][column];
    }

    public int getScore() {
        return score;
    }

    public boolean isCompleted() {
        return completed;
    }

    void recordMove(int row, int column, boolean correct, int score,
                    boolean completed, boolean saveFailed) {
        this.incorrect[row][column] = !correct;
        this.score = score;
        this.completed = completed;
        if (saveFailed) {
            message = "Could not save your score. Edit a cell and finish again to retry.";
        } else if (completed) {
            message = "Puzzle complete! Your score was saved.";
        } else {
            message = "Puzzle in progress.";
        }
    }
}
