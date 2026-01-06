# 🧩 MineSweeper – Software Engineering & Quality Assurance Project

A Java-based implementation of the classic **Minesweeper** game, designed as part of the **Software Engineering and Quality Assurance** course.  
The project follows structured design principles and includes testing, scoring logic, and multiple difficulty levels.

## 👥 Team
- Amit Malik  
- Nir Manor  
- Arbel Askayo  
- Maksim Averman  

## 🎯 Features
- Three board sizes: 9×9, 13×13, 16×16  
- Scoring and penalty system  
- Question-based bonus rounds  
- Difficulty levels (Easy, Intermediate, Hard)  
- Two-player mode with automatic score tracking  
- Persistent game history (CSV-based data storage)

## 🧠 Technical Details
- Language: **Java**  
- IDE: **IntelliJ IDEA / Eclipse**  
- Architecture: **MVC pattern**  
- Version control: **Git & GitHub**

- To Clone this repository  
  ```git clone https://github.com/amitalmiko/Panda-MineSweeper-SE-Course.git```

## 🔐 Admin Question Management

The game includes an admin panel for managing the question bank used in Question tiles.

### How to Access
1. From the main menu, click **"Admin"**
2. Login with credentials:
   - **Username:** `admin`
   - **Password:** `admin123`
   
   (Credentials are configurable in `Constants.java`)

### Features
- **Add** new questions with difficulty levels (Easy, Intermediate, Hard, Expert)
- **Edit** existing questions
- **Delete** questions (with confirmation)
- **Save** changes to persist to `questions.csv`

### Important Notes
- Changes are only saved when you click **"Save Changes"**
- A visual indicator (*) shows when there are unsaved changes
- Exiting without saving will prompt a warning dialog
- **Minimum requirements:** 20 total questions, with at least 5 per difficulty level
- The external `questions.csv` file is saved in the same directory as the JAR file
- On next game start, the game will load questions from the external file if it exists

## Requirements Traceability Matrix

| Req ID | Description | Model / Controller | View | Tests |
|---|---|---|---|---|
| DC-005A | Data Persistence (CSV) | [SysData.java](src/main/java/com/minesweeper/model/SysData.java) | - | [SysDataTest.java](unittests/com/minesweeper/model/SysDataTest.java) |
| FR-END-001 | Victory Condition | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-INIT-001 | Game Initialization Logic | [GameManager.java](src/main/java/com/minesweeper/model/GameManager.java) | [MainMenuView.java](src/main/java/com/minesweeper/view/MainMenuView.java) | - |
| FR-INIT-002 | Player Class & Logic | [Player.java](src/main/java/com/minesweeper/model/Player.java)<br>[GameManager.java](src/main/java/com/minesweeper/model/GameManager.java) | [GameSetupView.java](src/main/java/com/minesweeper/view/GameSetupView.java) | - |
| FR-INIT-003 | Board Generation & Tile Management | [GameBoard.java](src/main/java/com/minesweeper/model/board/GameBoard.java)<br>[GameManager.java](src/main/java/com/minesweeper/model/GameManager.java) | [BoardPanel.java](src/main/java/com/minesweeper/view/BoardPanel.java) | [GameBoardTest.java](unittests/com/minesweeper/model/board/GameBoardTest.java) |
| FR-INIT-004 | Difficulty Configuration | [Difficulty.java](src/main/java/com/minesweeper/model/Difficulty.java) | - | - |
| FR-INIT-005 | Game Start Parameters | - | - | [AcceptanceTest.java](unittests/AcceptanceTest.java) |
| FR-INIT-006 | Player Assignment | - | - | [AcceptanceTest.java](unittests/AcceptanceTest.java) |
| FR-MENU-001 | Menu Navigation | [MainMenuController.java](src/main/java/com/minesweeper/controller/MainMenuController.java) | [MainMenuView.java](src/main/java/com/minesweeper/view/MainMenuView.java) | - |
| FR-MINE-001 | Mine Defused State | [MineTile.java](src/main/java/com/minesweeper/model/tile/MineTile.java)<br>[GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-MINE-002 | Flagging & Right Click | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | [TileButton.java](src/main/java/com/minesweeper/view/TileButton.java) | - |
| FR-MINE-003 | Mine Counter Updates | - | [StatsPanel.java](src/main/java/com/minesweeper/view/StatsPanel.java) | - |
| FR-MINE-005 | Flag Scoring (+1/-3) | [ScoreLifeManager.java](src/main/java/com/minesweeper/model/ScoreLifeManager.java) | - | - |
| FR-MINE-006 | Flag Visual Feedback | - | [TileButton.java](src/main/java/com/minesweeper/view/TileButton.java) | - |
| FR-QBANK-003 | Question Difficulty | [QuestionDifficulty.java](src/main/java/com/minesweeper/model/question/QuestionDifficulty.java) | - | - |
| FR-QBANK-004 | Question Bank Management | [QuestionBank.java](src/main/java/com/minesweeper/model/question/QuestionBank.java) | - | [QuestionBankTest.java](unittests/QuestionBankTest.java) |
| FR-QBANK-005 | Empty Bank Handling | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-QUEST-001 | Question Tile Logic | [QuestionTile.java](src/main/java/com/minesweeper/model/tile/QuestionTile.java)<br>[GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | [QuestionTileTest.java](unittests/QuestionTileTest.java) |
| FR-QUEST-002 | Activation Cost Validation | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-QUEST-003 | Question Data & Selection | [Question.java](src/main/java/com/minesweeper/model/question/Question.java)<br>[QuestionBank.java](src/main/java/com/minesweeper/model/question/QuestionBank.java)<br>[GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | [QuestionBankTest.java](unittests/QuestionBankTest.java) |
| FR-QUEST-005 | Answer Submission | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-QUEST-006 | Response Scoring | [QuestionScorer.java](src/main/java/com/minesweeper/model/question/QuestionScorer.java)<br>[GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | [QuestionScorerTest.java](unittests/QuestionScorerTest.java) |
| FR-SCORE-001 | Score/Hearts Tracking | [ScoreLifeManager.java](src/main/java/com/minesweeper/model/ScoreLifeManager.java) | - | [ScoreLifeManagerTest.java](unittests/ScoreLifeManagerTest.java) |
| FR-SCORE-002 | Score Management | [ScoreLifeManager.java](src/main/java/com/minesweeper/model/ScoreLifeManager.java) | - | [ScoreLifeManagerTest.java](unittests/ScoreLifeManagerTest.java) |
| FR-SCORE-004 | Heart Scoring | [ScoreLifeManager.java](src/main/java/com/minesweeper/model/ScoreLifeManager.java) | - | - |
| FR-SCORE-005 | Flag Toggling | [GameBoard.java](src/main/java/com/minesweeper/model/board/GameBoard.java) | - | - |
| FR-SCORE-007 | Activation Cost Deduction | [ScoreLifeManager.java](src/main/java/com/minesweeper/model/ScoreLifeManager.java)<br>[Constants.java](src/main/java/com/minesweeper/model/Constants.java) | - | - |
| FR-SCORE-008 | Score Floor Enforcement | [ScoreLifeManager.java](src/main/java/com/minesweeper/model/ScoreLifeManager.java) | - | [ScoreLifeManagerTest.java](unittests/ScoreLifeManagerTest.java) |
| FR-SCORE-009 | Hearts Cap | [ScoreLifeManager.java](src/main/java/com/minesweeper/model/ScoreLifeManager.java) | - | [ScoreLifeManagerTest.java](unittests/ScoreLifeManagerTest.java) |
| FR-SURP-001 | Surprise Tile Logic | [SurpriseTile.java](src/main/java/com/minesweeper/model/tile/SurpriseTile.java)<br>[GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | [SurpriseTileTest.java](unittests/SurpriseTileTest.java) |
| FR-SURP-002 | Surprise Cost Validation | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-SURP-003 | Surprise Random Outcome | [SurpriseTile.java](src/main/java/com/minesweeper/model/tile/SurpriseTile.java) | - | - |
| FR-SURP-004 | Surprise Effect Application | [SurpriseTile.java](src/main/java/com/minesweeper/model/tile/SurpriseTile.java)<br>[GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-SURP-005 | Surprise Outcome Message | - | [GameView.java](src/main/java/com/minesweeper/view/GameView.java) | - |
| FR-SW-002 | Data Loading | [SysData.java](src/main/java/com/minesweeper/model/SysData.java) | - | [SysDataTest.java](unittests/com/minesweeper/model/SysDataTest.java) |
| FR-HIST-001 | Game History Model | [GameRecord.java](src/main/java/com/minesweeper/model/GameRecord.java)<br>[SysData.java](src/main/java/com/minesweeper/model/SysData.java) | - | - |
| FR-HIST-005 | Load/Save History | [SysData.java](src/main/java/com/minesweeper/model/SysData.java) | - | - |
| FR-UI-009 | Game History View | - | [GameHistoryView.java](src/main/java/com/minesweeper/view/GameHistoryView.java) | - |
| FR-END-006 | Auto-save Game Results | [GameManager.java](src/main/java/com/minesweeper/model/GameManager.java) | - | - |
| FR-QBANK-006 | Admin Question Management | [AdminController.java](src/main/java/com/minesweeper/controller/AdminController.java) | [AdminDashboardView.java](src/main/java/com/minesweeper/view/AdminDashboardView.java)<br>[AdminLoginView.java](src/main/java/com/minesweeper/view/AdminLoginView.java) | [SysDataTest.java](tests/unit_tests/com/minesweeper/model/SysDataTest.java) |
| FR-TILE-001 | Tile Hierarchy | [Tile.java](src/main/java/com/minesweeper/model/tile/Tile.java)<br>[EmptyTile.java](src/main/java/com/minesweeper/model/tile/EmptyTile.java)<br>[MineTile.java](src/main/java/com/minesweeper/model/tile/MineTile.java)<br>[NumberTile.java](src/main/java/com/minesweeper/model/tile/NumberTile.java) | - | - |
| FR-TILE-002 | Active Player Validation | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-TILE-003 | Board Interaction Rules | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-TILE-004 | Flood Fill Algorithm | [GameBoard.java](src/main/java/com/minesweeper/model/board/GameBoard.java) | - | [GameBoardTest.java](unittests/com/minesweeper/model/board/GameBoardTest.java) |
| FR-TILE-005 | Number Calculation | [GameBoard.java](src/main/java/com/minesweeper/model/board/GameBoard.java) | - | - |
| FR-TILE-006 | Turn Management | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-TILE-008 | Special Tile Visuals | - | [TileButton.java](src/main/java/com/minesweeper/view/TileButton.java) | - |
| FR-TURN-001 | Turn Handling | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-TURN-002 | Player Info Panels | - | [StatsPanel.java](src/main/java/com/minesweeper/view/StatsPanel.java) | - |
| FR-TURN-003 | Turn Switching | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | [StatsPanel.java](src/main/java/com/minesweeper/view/StatsPanel.java) | - |
| FR-TURN-004 | Turn Validation | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | - | - |
| FR-UI-001 | Main Game Layout | - | [GameView.java](src/main/java/com/minesweeper/view/GameView.java)<br>[BoardPanel.java](src/main/java/com/minesweeper/view/BoardPanel.java) | - |
| FR-UI-002 | Main Menu View | [MainMenuController.java](src/main/java/com/minesweeper/controller/MainMenuController.java) | [MainMenuView.java](src/main/java/com/minesweeper/view/MainMenuView.java) | - |
| FR-UI-003 | Special Tile Clicks | [GameController.java](src/main/java/com/minesweeper/controller/GameController.java) | [GameView.java](src/main/java/com/minesweeper/view/GameView.java) | - |
| FR-UI-004 | Game Setup Dialog | [SetupController.java](src/main/java/com/minesweeper/controller/SetupController.java) | [GameSetupView.java](src/main/java/com/minesweeper/view/GameSetupView.java) | - |
| FR-UI-005 | Question Dialog | - | [QuestionDialog.java](src/main/java/com/minesweeper/view/QuestionDialog.java) | - |
| FR-UI-006 | Activation Dialog | - | [ActivationDialog.java](src/main/java/com/minesweeper/view/ActivationDialog.java) | - |
| FR-UI-010 | Insufficient Points Popup | - | [GameView.java](src/main/java/com/minesweeper/view/GameView.java) | - |
