package UseCase.Correctness;

public class CorrectnessOutputData {
    private final int column;
    private final int row;
    private final boolean correct;

    private final int score;
    private final boolean completed;
    private final boolean saveFailed;

    public CorrectnessOutputData(int row, int column, boolean correct, int score,
                                 boolean completed, boolean saveFailed) {
        this.column = column;
        this.row = row;
        this.correct = correct;
        this.score = score;
        this.completed = completed;
        this.saveFailed = saveFailed;
    }

    public int getColumn() {
        return column;
    }

    public int getRow() {
        return row;
    }

    public boolean isCorrect() {
        return correct;
    }

    public int getScore() {
        return score;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isSaveFailed() {
        return saveFailed;
    }
}
