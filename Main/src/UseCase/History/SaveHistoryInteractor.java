package UseCase.History;

import Entity.History;
import Entity.SudokuGame;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;

public class SaveHistoryInteractor implements SaveHistoryInputBoundary {

    private final HistoryDataAccessInterface historyDAO;

    public SaveHistoryInteractor(HistoryDataAccessInterface historyDAO) {
        this.historyDAO = historyDAO;
    }

    @Override
    public boolean execute(SudokuGame sudokuGame, String username) {
        if (sudokuGame.isCompleted() && !sudokuGame.isHistorySaved()) {
            History history = new History(
                    username,
                    sudokuGame.getDifficulty(),
                    LocalDateTime.now(),
                    sudokuGame.getScore()
            );
            try {
                historyDAO.saveHistory(history);
                sudokuGame.markHistorySaved();
            } catch (UncheckedIOException exception) {
                return false;
            }
        }
        return true;
    }
}