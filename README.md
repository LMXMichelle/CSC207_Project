# Sudoku207

## Team Information

### Team Members

- Michelle Liang
- Emma Chang

---

## Project Description

### Domain

Sudoku207 is a Java Swing desktop application developed for CSC207 at the University of Toronto. Players sign in, choose a difficulty, and start a new 9 × 9 puzzle. The app highlights incorrect entries and updates the score as they play. Completed puzzles and their final scores appear in **My History**. Each row, column, and 3 × 3 box in a completed puzzle must contain the digits 1 through 9.

---

## User Stories

### User Story 1 — Log In

As a returning player, I want to log in so I can reach the game menu.

### User Story 2 — Start a New Game

As a player, I want to load a new puzzle at a difficulty I choose so I can play at my skill level.

### User Story 3 — Check Correctness

As a player, I want to see incorrect entries highlighted as I play so I can fix mistakes before finishing the puzzle.

### User Story 4 — History

As a returning player, I want to see the difficulty, completion time, and final score of my completed puzzles so I can track my results across games.

### User Story 5 — Scoring

As a player, I want to see my score update as I enter numbers so I can see how correct entries and mistakes affect my result.

---

## Use Cases

### Use Case 1 — Log In

A returning player enters their username and password on the login screen. The app checks the credentials and opens the game menu if they are valid. If the credentials are invalid, the app displays an error and lets the player try again.

### Use Case 2 — Start a New Game

From the game menu, the player selects **Play Sudoku**, chooses a difficulty, and clicks **New Game**. The app retrieves a puzzle and its solution from Sugoku, then displays the board with a score of 0. If the puzzle fails to load, the app displays an error and lets the player try again.

### Use Case 3 — Check Correctness

Whenever the player enters a digit in an editable cell, the app checks it against the solution. An incorrect entry is highlighted in red. The highlight is removed when the player enters the correct digit or clears the cell.

### Use Case 4 — History

When a player completes a puzzle, the app saves the difficulty, completion time, and final score under the player's account. The player can select **My History** from the game menu to view those records. An older record without a saved score displays a dash in the **Score** column.

### Use Case 5 — Scoring

Each new game starts at 0. The board displays the updated score after each edit.

- Each originally blank cell is worth 10 points while it holds the correct digit. Clearing the cell removes those 10 points.
- Each wrong entry costs 5 points. Clearing a wrong digit keeps the penalty. Typing the same digit again without changing or clearing the cell leaves the score unchanged.
- The displayed score is the greater of 0 and the points from correct cells minus all penalties accumulated during the game.
- A puzzle's maximum score is 10 times its original number of blank cells, so the maximum can vary between puzzles at the same difficulty.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Emma Chang | Log In |
| Michelle Liang | Start a New Game |
| Emma Chang | Check Correctness |
| Emma Chang | History |
| Michelle Liang | Scoring |

---

## Entities

### SudokuGame

`SudokuGame` represents a Sudoku puzzle. It holds the initial board, the current board, the solution, and the difficulty. The initial board distinguishes original clues from cells the player can fill. The entity tracks correctly filled cells and mistakes to calculate the score.

### User Account

`User` represents the player account and holds the username and password used for sign-in.

### History

`History` represents one completed puzzle. It holds the player's username, the difficulty, the completion time, and the final score when available.

---

## API Usage

**API Name** — Sugoku

**Documentation** — [Sugoku API documentation](https://github.com/bertoort/sugoku#api)

The New Game use case calls `SugokuDataAccessObject` through `NewGameDataAccessInterface`. The data access object requests a puzzle from `GET /board?difficulty=<difficulty>` and sends the same board to `POST /solve` to obtain its solution. It parses the JSON responses and creates the `SudokuGame` used by the app. Java Swing renders the board.

---

## Design Diagrams

The class diagram shows the New Game implementation. The sequence diagrams cover login, puzzle loading, live correctness and scoring, and viewing history.

### UML Class Diagram

```mermaid
classDiagram
    direction TB
    class NewGameInputBoundary {
        <<interface>>
    }
    class NewGameDataAccessInterface {
        <<interface>>
    }
    class NewGameOutputBoundary {
        <<interface>>
    }
    class GameStore {
        <<interface>>
    }
    NewGameController ..> NewGameInputBoundary
    NewGameInputBoundary <|.. NewGameInteractor
    NewGameInteractor ..> NewGameDataAccessInterface
    NewGameInteractor ..> GameStore
    NewGameInteractor ..> NewGameOutputBoundary
    NewGameOutputBoundary <|.. NewGamePresenter
    NewGameDataAccessInterface <|.. SugokuDataAccessObject
    GameStore <|.. InMemoryGameStore
    SugokuDataAccessObject ..> SudokuGame
    InMemoryGameStore --> SudokuGame
    NewGamePresenter --> SudokuViewModel
    SudokuView ..> SudokuViewModel
```

### Sequence Diagrams

#### Log In

```mermaid
sequenceDiagram
    actor Player
    participant UI as Login screen
    participant Login as Login use case
    Player->>UI: Submit credentials
    UI->>Login: Check credentials
    alt Credentials accepted
        Login-->>UI: Report success
        UI-->>Player: Open game menu
    else Credentials rejected
        Login-->>UI: Report failure
        UI-->>Player: Stay on login screen
    end
```

#### Start a New Game

```mermaid
sequenceDiagram
    actor Player
    participant UI as Swing UI
    participant UseCase as NewGameInteractor
    participant DAO as SugokuDataAccessObject
    participant API as Sugoku API

    Player->>UI: Choose difficulty and start a game
    UI->>UseCase: Submit request through controller
    UseCase->>DAO: Fetch puzzle
    DAO->>API: GET board
    alt Puzzle and solution load successfully
        API-->>DAO: Return initial board
        DAO->>API: POST board to solve
        API-->>DAO: Return solution
        DAO-->>UseCase: Return SudokuGame
        Note over UseCase: Save the current game in memory
        UseCase-->>UI: Publish board through presenter
        UI-->>Player: Display puzzle with a score of 0
    else Puzzle or solution request fails
        API-->>DAO: Return error or time out
        DAO-->>UseCase: Report failure
        UseCase-->>UI: Publish error through presenter
        UI-->>Player: Show error message
    end
```

#### Check Correctness and Update Score

```mermaid
sequenceDiagram
    actor Player
    participant Board as Sudoku board
    participant Check as CorrectnessInteractor
    participant Game as SudokuGame
    participant Save as SaveHistoryInteractor

    Player->>Board: Enter or clear a digit
    Board->>Check: Submit cell edit through controller
    Check->>Game: Update cell and scoring state
    Check->>Save: Check whether the game should be recorded
    opt Puzzle completed and history not yet saved
        Note over Save: Store difficulty, completion time, and final score
    end
    Check->>Game: Read correctness and current score
    Game-->>Check: Return result
    Check-->>Board: Publish correctness and score through presenter
    Board-->>Player: Highlight wrong entries and display updated score
```

#### View History

```mermaid
sequenceDiagram
    actor Player
    participant Menu as Game menu
    participant ViewHistory as ViewHistoryInteractor
    participant Data as FileHistoryDataAccessObject
    participant Screen as My History

    Player->>Menu: Select My History
    Menu->>ViewHistory: Request records for the signed-in player
    ViewHistory->>Data: Read the player's records
    Data-->>ViewHistory: Return completed games
    ViewHistory-->>Screen: Publish records through presenter
    Menu->>Screen: Open history screen
    Screen-->>Player: Show difficulty, completion time, and score
```

---

## How to Run

1. Clone the team repository and open `CSC207_Project` in IntelliJ IDEA.
2. Set the project JDK in **File → Project Structure → Project**. The included IntelliJ configuration specifies JDK 26.
3. If needed, right-click `Main/src` and select **Mark Directory as → Sources Root**.
4. Open `Main/src/Main.java` and run its `main` method.
5. Sign in, select **Play Sudoku**, choose a difficulty, and click **New Game**.
6. Enter digits to see correctness feedback and your current score. To see completed games, return to the game menu and select **My History**.

---

## Notes

- Loading a new puzzle requires an internet connection.
- The app stores completed games locally in `history.csv`.
- We refactored and built the login use case based on the ca-login lab repo
