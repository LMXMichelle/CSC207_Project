package Framework_and_Driver.DataAccess;

import Entity.SudokuGame;
import org.junit.jupiter.api.Test;
import support.Puzzles;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import java.io.IOException;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.*;

class SugokuDataAccessObjectTest {
    private final StubClient client = new StubClient();
    private final SugokuDataAccessObject dao = new SugokuDataAccessObject(
            client, URI.create("https://sugoku.test/"), Duration.ofSeconds(5));

    @Test
    void requestsBoardAndPostsItToSolveEndpoint() throws Exception {
        int[][] board = Puzzles.game("medium").getInitialBoard();
        int[][] solution = Puzzles.solution();
        client.reply(200, "{\"board\":" + Arrays.deepToString(board) + "}");
        client.reply(200, "{\"status\":\"solved\",\"solution\":"
                + Arrays.deepToString(solution) + "}");

        SudokuGame game = dao.fetchGame("medium");

        assertEquals(2, client.requests.size());
        HttpRequest boardRequest = client.requests.get(0);
        assertEquals("GET", boardRequest.method());
        assertEquals("/board?difficulty=medium",
                boardRequest.uri().getRawPath() + "?" + boardRequest.uri().getRawQuery());
        HttpRequest solveRequest = client.requests.get(1);
        assertEquals("POST", solveRequest.method());
        assertEquals("/solve", solveRequest.uri().getPath());
        assertEquals("application/x-www-form-urlencoded",
                solveRequest.headers().firstValue("Content-Type").orElseThrow());
        assertTrue(solveRequest.bodyPublisher().orElseThrow().contentLength() > 0);
        assertEquals("medium", game.getDifficulty());
        assertArrayEquals(board, game.getInitialBoard());
        assertArrayEquals(solution, game.getSolution());
    }

    @Test
    void rejectsUnsupportedDifficultyBeforeRequestingPuzzle() {
        assertThrows(IllegalArgumentException.class, () -> dao.fetchGame("expert"));
        assertTrue(client.requests.isEmpty());
    }

    @Test
    void reportsHttpErrorWithoutRequestingSolution() {
        client.reply(503, "{}");
        IOException error = assertThrows(IOException.class, () -> dao.fetchGame("easy"));
        assertTrue(error.getMessage().contains("503"));
        assertEquals(1, client.requests.size());
    }

    @Test
    void rejectsMalformedBoard() {
        client.reply(200, "{\"board\":[[1]]}");
        IOException error = assertThrows(IOException.class, () -> dao.fetchGame("easy"));
        assertTrue(error.getMessage().contains("Invalid board"));
        assertEquals(1, client.requests.size());
    }

    @Test
    void rejectsResponseWhenServerCannotSolveBoard() {
        int[][] board = Puzzles.game("easy").getInitialBoard();
        client.reply(200, "{\"board\":" + Arrays.deepToString(board) + "}");
        client.reply(200, "{\"status\":\"unsolved\"}");
        IOException error = assertThrows(IOException.class, () -> dao.fetchGame("easy"));
        assertTrue(error.getMessage().contains("did not solve"));
    }

    @Test
    void rejectsInvalidSudokuSolution() {
        int[][] board = Puzzles.game("easy").getInitialBoard();
        int[][] solution = Puzzles.solution();
        solution[0][0] = 2;
        client.reply(200, "{\"board\":" + Arrays.deepToString(board) + "}");
        client.reply(200, "{\"status\":\"solved\",\"solution\":"
                + Arrays.deepToString(solution) + "}");
        IOException error = assertThrows(IOException.class, () -> dao.fetchGame("easy"));
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
    }

    private static final class StubClient extends HttpClient {
        private final List<HttpRequest> requests = new ArrayList<>();
        private final Deque<Response> responses = new ArrayDeque<>();

        void reply(int status, String body) {
            responses.addLast(new Response(status, body));
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler) {
            requests.add(request);
            return (HttpResponse<T>) responses.removeFirst();
        }

        @Override
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(
                HttpRequest request, HttpResponse.BodyHandler<T> handler) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(
                HttpRequest request, HttpResponse.BodyHandler<T> handler,
                HttpResponse.PushPromiseHandler<T> pushHandler) {
            throw new UnsupportedOperationException();
        }

        @Override public Optional<CookieHandler> cookieHandler() { return Optional.empty(); }
        @Override public Optional<Duration> connectTimeout() { return Optional.empty(); }
        @Override public Redirect followRedirects() { return Redirect.NEVER; }
        @Override public Optional<ProxySelector> proxy() { return Optional.empty(); }
        @Override public SSLContext sslContext() { throw new UnsupportedOperationException(); }
        @Override public SSLParameters sslParameters() { return new SSLParameters(); }
        @Override public Optional<Authenticator> authenticator() { return Optional.empty(); }
        @Override public Version version() { return Version.HTTP_1_1; }
        @Override public Optional<Executor> executor() { return Optional.empty(); }
    }

    private static final class Response implements HttpResponse<String> {
        private final int status;
        private final String body;

        Response(int status, String body) {
            this.status = status;
            this.body = body;
        }

        @Override public int statusCode() { return status; }
        @Override public String body() { return body; }
        @Override public HttpRequest request() { throw new UnsupportedOperationException(); }
        @Override public Optional<HttpResponse<String>> previousResponse() { return Optional.empty(); }
        @Override public HttpHeaders headers() { return HttpHeaders.of(Map.of(), (name, value) -> true); }
        @Override public Optional<SSLSession> sslSession() { return Optional.empty(); }
        @Override public URI uri() { throw new UnsupportedOperationException(); }
        @Override public HttpClient.Version version() { return HttpClient.Version.HTTP_1_1; }
    }
}
