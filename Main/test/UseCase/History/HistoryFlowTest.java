package UseCase.History;

import Entity.History;
import Entity.SudokuGame;
import Framework_and_Driver.DataAccess.FileHistoryDataAccessObject;
import InterfaceAdapter.History.HistoryViewModel;
import InterfaceAdapter.History.ViewHistoryController;
import InterfaceAdapter.History.ViewHistoryPresenter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.Puzzles;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class HistoryFlowTest {
    @TempDir Path temp;

    @Test
    void savesCompletedGameOnceAndShowsOnlyCurrentUsersHistory() {
        Path file = temp.resolve("history.csv");
        FileHistoryDataAccessObject dao = new FileHistoryDataAccessObject(file.toString());
        SaveHistoryInteractor save = new SaveHistoryInteractor(dao);
        SudokuGame game = Puzzles.game("hard");
        save.execute(game, "alice");
        assertFalse(game.isHistorySaved());
        assertFalse(Files.exists(file));

        game.updateCell(0, 0, 1);
        game.updateCell(0, 1, 2);
        save.execute(game, "alice");
        save.execute(game, "alice");
        assertTrue(game.isHistorySaved());
        dao.saveHistory(new History("bob", "easy", LocalDateTime.now(), 10));

        HistoryViewModel model = new HistoryViewModel();
        AtomicInteger changes = new AtomicInteger();
        model.addPropertyChangeListener(event -> changes.incrementAndGet());
        ViewHistoryController view = new ViewHistoryController(new ViewHistoryInteractor(
                new FileHistoryDataAccessObject(file.toString()), new ViewHistoryPresenter(model)));
        view.execute("alice");
        List<History> rows = model.getState().getHistories();
        assertEquals(1, rows.size());
        assertEquals("alice", rows.get(0).getUsername());
        assertEquals("hard", rows.get(0).getDifficulty());
        assertEquals(20, rows.get(0).getScore().intValue());
        assertNotNull(rows.get(0).getCompletedTime());
        assertEquals(1, changes.get());

        view.execute("nobody");
        assertTrue(model.getState().getHistories().isEmpty());
    }

    @Test
    void readsLegacyRowsWithNoScore() throws Exception {
        Path file = temp.resolve("history.csv");
        Files.writeString(file, "alice,easy,2026-11-30T12:00\n");
        History row = new FileHistoryDataAccessObject(file.toString()).getHistory("alice").get(0);
        assertEquals(LocalDateTime.of(2026, 11, 30, 12, 0), row.getCompletedTime());
        assertNull(row.getScore());
    }

    @Test
    void storageFailureLeavesCompletedGameUnsaved() {
        FileHistoryDataAccessObject dao = new FileHistoryDataAccessObject(
                temp.resolve("missing").resolve("history.csv").toString());
        SudokuGame game = Puzzles.game("easy");
        game.updateCell(0, 0, 1);
        game.updateCell(0, 1, 2);
        SaveHistoryInteractor save = new SaveHistoryInteractor(dao);
        assertThrows(UncheckedIOException.class, () -> save.execute(game, "alice"));
        assertFalse(game.isHistorySaved());
        assertTrue(game.isCompleted());
    }
}
