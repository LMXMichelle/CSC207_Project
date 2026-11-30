package UseCase.Correctness;

import Entity.SudokuGame;
import UseCase.History.SaveHistoryInputBoundary;
import UseCase.NewGame.GameStore;

import java.io.UncheckedIOException;

public class CorrectnessInteractor implements CorrectnessInputBoundary {
    private final GameStore gameStore;
    private final CorrectnessOutputBoundary presenter;
    private final SaveHistoryInputBoundary saveHistoryInteractor;

    public CorrectnessInteractor(GameStore GameStore, CorrectnessOutputBoundary Presenter,
                                 SaveHistoryInputBoundary saveHistoryInteractor){
        this.gameStore = GameStore;
        this.presenter = Presenter;
        this.saveHistoryInteractor = saveHistoryInteractor;
    }

    @Override
    public void execute(CorrectnessInputData correctnessInputData){
        SudokuGame currentGame = gameStore.getCurrentGame();
        if (currentGame == null || currentGame.isHistorySaved()) {
            return;
        }

        int column = correctnessInputData.getColumn();
        int row = correctnessInputData.getRow();
        int input = correctnessInputData.getInput();
        String username = correctnessInputData.getUsername();

        currentGame.updateCell(row, column, input);

        boolean saveFailed = false;
        try {
            saveHistoryInteractor.execute(currentGame, username);
        } catch (UncheckedIOException exception) {
            saveFailed = true;
        }

        presenter.prepareView(new CorrectnessOutputData(
                row, column, currentGame.isCorrectInput(row, column, input),
                currentGame.getScore(), currentGame.isHistorySaved(), saveFailed));
    }
}
