package Entity;

public final class SudokuGame {
    private static final int POINTS_PER_CORRECT_CELL = 10;
    private static final int POINTS_PER_MISTAKE = 5;
    private final int[][] initialBoard;
    private final int[][] solution;
    private final String difficulty;
    private final int[][] currentBoard;
    private final int emptyCellCount;
    private int correctCellCount;
    private long mistakes;
    private boolean historySaved = false;

    public SudokuGame(int[][] board, int[][] solution, String difficulty) {
        validateShape(board);
        validateShape(solution);
        int emptyCells = 0;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                int given = board[r][c];
                int answer = solution[r][c];
                if (given == 0) {
                    emptyCells++;
                }
                if (given < 0
                        || given > 9
                        || answer < 1
                        || answer > 9
                        || (given != 0 && given != answer)) {
                    throw new IllegalArgumentException("Invalid puzzle or mismatched solution");
                }
            }
        }
        // Each row, column, and 3×3 box must contain the digits 1 through 9 exactly once.
        for (int i = 0; i < 9; i++) {
            boolean[] row = new boolean[10], col = new boolean[10], box = new boolean[10];
            for (int j = 0; j < 9; j++) {
                int a = solution[i][j], b = solution[j][i];
                int k = solution[(i / 3) * 3 + j / 3][(i % 3) * 3 + j % 3];
                if (row[a] || col[b] || box[k]) {
                    throw new IllegalArgumentException("Invalid Sudoku solution");
                }
                row[a] = true;
                col[b] = true;
                box[k] = true;
            }
        }
        this.emptyCellCount = emptyCells;
        this.initialBoard = copy(board);
        this.solution = copy(solution);
        this.difficulty = difficulty;
        this.currentBoard = copy(board);
    }

    private static void validateShape(int[][] board) {
        if (board == null || board.length != 9)
            throw new IllegalArgumentException("Expected 9 rows");
        for (int[] row : board) {
            if (row == null || row.length != 9)
                throw new IllegalArgumentException("Expected 9 columns");
        }
    }

    public static int[][] copy(int[][] board) {
        int[][] result = new int[board.length][];
        for (int i = 0; i < board.length; i++) result[i] = board[i].clone();
        return result;
    }

    public int[][] getInitialBoard() {
        return copy(initialBoard);
    }

    public int[][] getSolution() {
        return copy(solution);
    }

    public String getDifficulty() {
        return difficulty;
    }

    public boolean isHistorySaved() {
        return historySaved;
    }

    public void updateCell(int row, int column, int input){
        if (input < 0 || input > 9 ||
                row < 0 || row > 8 ||
                column < 0 || column > 8){
            throw new IllegalArgumentException("Invalid cell or input");
        }
        int previous = currentBoard[row][column];
        if (historySaved || initialBoard[row][column] != 0 || previous == input) {
            return;
        }

        int answer = solution[row][column];
        if (previous == answer) {
            correctCellCount--;
        }
        if (input == answer) {
            correctCellCount++;
        } else if (input != 0) {
            mistakes++;
        }
        currentBoard[row][column] = input;
    }

    public boolean isCorrectInput(int row, int column, int input) {
        return input == 0 || input == solution[row][column];
    }

    public int getScore() {
        return (int) Math.max(0, correctCellCount * POINTS_PER_CORRECT_CELL
                - mistakes * POINTS_PER_MISTAKE);
    }

    public boolean isCompleted() {
        return correctCellCount == emptyCellCount;
    }

    public void markHistorySaved() {
        this.historySaved = true;
    }
}
