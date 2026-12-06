package UseCase.NewGame;

import Entity.SudokuGame;

/** Defines how to store and retrieve the current game. Other use cases can reuse this interface. */
public interface GameStore {
    void save(SudokuGame game);

    SudokuGame getCurrentGame();
}
