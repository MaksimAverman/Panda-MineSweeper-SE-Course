# Testing Notes

## Overview
This package contains acceptance tests for the Minesweeper game, based on the Scrum Report for Iteration 1.
The tests are implemented using JUnit 5 and cover the following functional requirements:

- **FR-INIT-005, FR-INIT-006**: Game Start & Parameters
- **FR-UI-001, FR-TURN-003**: Board Display & Player Indicators
- **FR-TILE-004, FR-TURN-004**: Tile Revelation & Turn Switching
- **FR-MINE-005, FR-MINE-006**: Flag Placement & Scoring

## Running Tests
You can run the tests using Maven:

```bash
mvn test -Dtest=AcceptanceTests
```

## Manual Testing
A manual test runner is available in `src/test/java/com/minesweeper/manual/TestMain.java`.
You can run it to see the game logic in action on the console.

## Test Coverage
- `testGameStart`: Verifies game initialization, difficulty settings, and player assignment.
- `testBoardDisplayAndIndicators`: Verifies board creation and active player indicators.
- `testTileRevelationAndTurnSwitching`: Verifies tile interaction (left click) and turn switching logic.
- `testFlagPlacementAndScoring`: Verifies flag placement (right click), turn switching on flag, and flag removal.

## Notes
- The tests assume a standard game flow managed by `GameManager` and `GameController`.
- Turn switching is enforced by the controller. Tests must account for turn changes after valid moves.
