package UseCase.NewGame;

import Entity.SudokuGame;
import Framework_and_Driver.DataAccess.InMemoryGameStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import support.Puzzles;

import java.io.IOException;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class NewGameInteractorTest implements NewGameOutputBoundary {
    private final InMemoryGameStore store = new InMemoryGameStore();
    private final SudokuGame previousGame = Puzzles.game("easy");
    private NewGameOutputData output;
    private String error;

    @ParameterizedTest
    @ValueSource(strings = {" EASY ", "Medium", "hard"})
    void startsGameAtNormalizedDifficulty(String input) {
        String expected = input.strip().toLowerCase(Locale.ROOT);
        SudokuGame game = Puzzles.game(expected);
        store.save(previousGame);
        execute(difficulty -> {
            assertEquals(expected, difficulty);
            return game;
        }, new NewGameInputData(input));

        assertSame(game, store.getCurrentGame());
        assertNull(error);
        assertEquals(expected, output.getDifficulty());
        assertArrayEquals(game.getInitialBoard(), output.getBoard());
        output.getBoard()[0][0] = 9;
        assertEquals(0, output.getBoard()[0][0]);
    }

    @Test
    void invalidDifficultySkipsPuzzleSource() {
        execute(difficulty -> fail("Unexpected puzzle request"), new NewGameInputData("expert"));
        assertEquals("Please choose easy, medium or hard.", error);
        assertNull(output);
        assertNull(store.getCurrentGame());
    }

    @Test
    void missingInputSkipsPuzzleSource() {
        execute(difficulty -> fail("Unexpected puzzle request"), null);
        assertEquals("Please choose easy, medium or hard.", error);
    }

    @Test
    void failedRequestPreservesPreviousGame() {
        assertLoadingFailure(difficulty -> { throw new IOException("offline"); });
    }

    @Test
    void missingPuzzlePreservesPreviousGame() {
        assertLoadingFailure(difficulty -> null);
    }

    @Test
    void interruptedRequestRestoresInterruptFlag() {
        try {
            execute(difficulty -> { throw new InterruptedException(); }, new NewGameInputData("easy"));
            assertTrue(Thread.currentThread().isInterrupted());
            assertEquals("Loading was interrupted. Please retry.", error);
            assertNull(store.getCurrentGame());
        } finally {
            Thread.interrupted();
        }
    }

    private void assertLoadingFailure(NewGameDataAccessInterface source) {
        store.save(previousGame);
        execute(source, new NewGameInputData("medium"));
        assertSame(previousGame, store.getCurrentGame());
        assertNull(output);
        assertEquals("Could not load a game. Check your connection and retry.", error);
    }

    private void execute(NewGameDataAccessInterface source, NewGameInputData input) {
        new NewGameInteractor(source, store, this).execute(input);
    }

    @Override
    public void prepareSuccessView(NewGameOutputData output) {
        this.output = output;
    }

    @Override
    public void prepareFailView(String message) {
        error = message;
    }
}
