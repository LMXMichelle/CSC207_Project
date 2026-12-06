package UseCase.History;

import Entity.SudokuGame;

public interface SaveHistoryInputBoundary {

    boolean execute(SudokuGame sudokuGame, String username);
}
