package InterfaceAdapter;

import Entity.SudokuGame;
import Framework_and_Driver.DataAccess.FileHistoryDataAccessObject;
import Framework_and_Driver.DataAccess.InMemoryGameStore;
import InterfaceAdapter.Correctness.CorrectnessController;
import InterfaceAdapter.Correctness.CorrectnessPresenter;
import InterfaceAdapter.NewGame.NewGameController;
import InterfaceAdapter.NewGame.NewGamePresenter;
import InterfaceAdapter.NewGame.SudokuViewModel;
import UseCase.Correctness.CorrectnessInteractor;
import UseCase.History.SaveHistoryInteractor;
import UseCase.NewGame.NewGameInteractor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.Puzzles;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SudokuFlowTest {
    @TempDir Path temp;

    @Test
    void startsPlaysSavesAndResetsGameAcrossApplicationLayers() {
        InMemoryGameStore store = new InMemoryGameStore();
        SudokuViewModel model = new SudokuViewModel();
        FileHistoryDataAccessObject history = new FileHistoryDataAccessObject(
                temp.resolve("history.csv").toString());
        NewGameController newGame = new NewGameController(new NewGameInteractor(
                Puzzles::game, store, new NewGamePresenter(model)));
        CorrectnessController edit = new CorrectnessController(new CorrectnessInteractor(
                store, new CorrectnessPresenter(model), new SaveHistoryInteractor(history)));

        model.beginLoading();
        assertTrue(model.getState().isLoading());
        newGame.execute("easy");
        assertFalse(model.getState().isLoading());
        assertTrue(model.getState().hasGame());
        assertEquals(1, model.getState().getGameVersion());

        edit.execute(0, 0, 9, "alice");
        assertTrue(model.getState().isIncorrect(0, 0));
        edit.execute(0, 0, 1, "alice");
        assertFalse(model.getState().isIncorrect(0, 0));
        assertEquals(5, model.getState().getScore());

        edit.execute(0, 1, 2, "alice");
        assertTrue(model.getState().isCompleted());
        assertEquals(15, model.getState().getScore());
        assertEquals(15, history.getHistory("alice").get(0).getScore().intValue());

        newGame.execute("hard");
        assertEquals(2, model.getState().getGameVersion());
        assertEquals("hard", model.getState().getDifficulty());
        assertEquals(0, model.getState().getScore());
        assertFalse(model.getState().isCompleted());
    }

    @Test
    void failedLoadPublishesErrorAndKeepsExistingGame() {
        SudokuViewModel model = new SudokuViewModel();
        InMemoryGameStore store = new InMemoryGameStore();
        NewGameController controller = new NewGameController(new NewGameInteractor(
                difficulty -> "easy".equals(difficulty) ? Puzzles.game(difficulty) : null,
                store, new NewGamePresenter(model)));
        controller.execute("easy");
        SudokuGame original = store.getCurrentGame();

        model.beginLoading();
        controller.execute("hard");

        assertSame(original, store.getCurrentGame());
        assertTrue(model.getState().hasGame());
        assertFalse(model.getState().isLoading());
        assertEquals(1, model.getState().getGameVersion());
        assertEquals("easy", model.getState().getDifficulty());
        assertTrue(model.getState().getMessage().contains("Could not load"));
    }
}
