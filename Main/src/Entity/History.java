package Entity;

import java.time.LocalDateTime;

public class History {
    private final String username;
    private final String difficulty;
    private final LocalDateTime completedTime;
    private final Integer score;

    public History(String username, String difficulty, LocalDateTime completedTime) {
        this(username, difficulty, completedTime, null);
    }

    public History(String username, String difficulty, LocalDateTime completedTime, Integer score) {
        this.username = username;
        this.difficulty = difficulty;
        this.completedTime = completedTime;
        this.score = score;
    }

    public String getUsername() {
        return username;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public Integer getScore() {
        return score;
    }

    public LocalDateTime getCompletedTime() {
        return completedTime;
    }
}
