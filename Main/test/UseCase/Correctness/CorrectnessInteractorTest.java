package UseCase.Correctness;

import Entity.SudokuGame;
import Framework_and_Driver.DataAccess.InMemoryGameStore;
import org.junit.jupiter.api.Test;
import support.Puzzles;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CorrectnessInteractorTest {
    private final SudokuGame game = Puzzles.game("easy");
    private final InMemoryGameStore store = new InMemoryGameStore();
    private final List<CorrectnessOutputData> outputs = new ArrayList<>();

    @Test
    void skipsPresentationAndSaveIfThereIsNoGameOrAlreadySaved() {
        CorrectnessInteractor interactor = new CorrectnessInteractor(
                store, outputs::add, (game, username) -> fail("Unexpected save"));
        interactor.execute(move(0, 1));
        store.save(game);
        game.markHistorySaved();
        interactor.execute(move(0, 1));
        assertTrue(outputs.isEmpty());
    }

    @Test
    void reportsWrongCorrectAndClearedCellsWithScore() {
        store.save(game);
        CorrectnessInteractor interactor = new CorrectnessInteractor(
                store, outputs::add, (current, username) -> {
                    assertSame(game, current);
                    assertEquals("alice", username);
                });
        interactor.execute(move(0, 1));
        interactor.execute(move(1, 9));
        interactor.execute(move(1, 0));
        assertTrue(outputs.get(0).isCorrect());
        assertEquals(10, outputs.get(0).getScore());
        CorrectnessOutputData wrong = outputs.get(1);
        assertEquals(0, wrong.getRow());
        assertEquals(1, wrong.getColumn());
        assertFalse(wrong.isCorrect());
        assertEquals(5, wrong.getScore());
        assertTrue(outputs.get(2).isCorrect());
        assertEquals(5, outputs.get(2).getScore());
        assertFalse(outputs.get(2).isCompleted());
    }

    @Test
    void reportsSaveFailureAndCanRetryCompletion() {
        store.save(game);
        CorrectnessInteractor interactor = new CorrectnessInteractor(
                store, outputs::add, (current, username) -> {
                    if (current.isCompleted()) {
                        if (outputs.size() == 1) {
                            throw new UncheckedIOException(new IOException("disk error"));
                        }
                        current.markHistorySaved();
                    }
                });
        interactor.execute(move(0, 1));
        interactor.execute(move(1, 2));
        assertTrue(outputs.get(1).isSaveFailed());
        assertFalse(outputs.get(1).isCompleted());
        assertFalse(game.isHistorySaved());

        interactor.execute(move(1, 2));
        assertTrue(outputs.get(2).isCompleted());
        assertFalse(outputs.get(2).isSaveFailed());
        assertEquals(20, outputs.get(2).getScore());
    }

    private static CorrectnessInputData move(int column, int value) {
        return new CorrectnessInputData(0, column, value, "alice");
    }
}
