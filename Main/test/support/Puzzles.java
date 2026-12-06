package support;

import Entity.SudokuGame;

public final class Puzzles {
    private Puzzles() {}

    public static int[][] solution() {
        int[][] grid = new int[9][9];
        for (int row = 0; row < 9; row++) {
            for (int column = 0; column < 9; column++) {
                grid[row][column] = (3 * row + row / 3 + column) % 9 + 1;
            }
        }
        return grid;
    }

    public static SudokuGame game(String difficulty) {
        int[][] solution = solution();
        int[][] board = SudokuGame.copy(solution);
        board[0][0] = 0;
        board[0][1] = 0;
        return new SudokuGame(board, solution, difficulty);
    }
}
