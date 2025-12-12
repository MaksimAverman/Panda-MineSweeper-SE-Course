# Tests Report
**Author:** Maksim Averman  
**Iteration:** Iteration 2  
**Date:** 2025

---

## 1. White-Box Testing

### Test ID: WB-03
**Description:** Verifying the board initialization logic in `GameBoard.initializeBoard()` which places mines, special tiles, and calculates numbered tiles correctly.

**Target Method:** `GameBoard.initializeBoard()`

**Code Snippet (Logic Representation):**

```java
private void initializeBoard() { // Node 1 (Start)
    placeMinesRandomly(mineCount); // Node 2
    placeSpecialTiles(); // Node 3
    calculateNumberedTiles(); // Node 4
} // Node 5 (End)
```

**Coverage Type:** Path Coverage (כיסוי מעברים) - Statement Coverage

**Control Flow Graph (CFG):**

```mermaid
flowchart TD
    N1["Node 1: Start / initializeBoard()"] --> N2["Node 2: placeMinesRandomly(mineCount)"]
    N2 --> N3["Node 3: placeSpecialTiles()"]
    N3 --> N4["Node 4: calculateNumberedTiles()"]
    N4 --> N5["Node 5: End"]
```

**Coverage Type Path Coverage (כיסוי מעברים) Transitions Covered:**
- **Node 1 -> Node 2**: Start to placeMinesRandomly
- **Node 2 -> Node 3**: placeMinesRandomly to placeSpecialTiles  
- **Node 3 -> Node 4**: placeSpecialTiles to calculateNumberedTiles
- **Node 4 -> Node 5**: calculateNumberedTiles to End

**Transitions Covered:**
- **Node 1 -> Node 2**: Start to placeMinesRandomly
- **Node 2 -> Node 3**: placeMinesRandomly to placeSpecialTiles
- **Node 3 -> Node 4**: placeSpecialTiles to calculateNumberedTiles
- **Node 4 -> Node 5**: calculateNumberedTiles to End

**General Test Case Definition:**

**Input:** `Difficulty.EASY` (9x9 board, 10 mines, 6 special tiles) with deterministic Random seed (12345)

**Expected Output:**
- Board has correct dimensions (9x9)
- Exactly 10 mines placed
- Exactly 6 special tiles placed (Question/Surprise)
- All remaining positions are NumberTile or EmptyTile
- All tiles are non-null

**Path in Graph:** `1 -> 2 -> 3 -> 4 -> 5`

**Edges Selected:** `(Start -> placeMines)`, `(placeMines -> placeSpecialTiles)`, `(placeSpecialTiles -> calculateNumberedTiles)`, `(calculateNumberedTiles -> End)`

---

## 2. Black-Box Testing

### Test ID: BB-03
**Feature:** Game Turn Switching

**Goal:** To verify that turns alternate correctly between players after game actions.

**Requirement:** "The system shall display active player name in status area and turns shall alternate between Player 1 and Player 2 after each completed action."

**Equivalence Class Partitioning (ECP):**

**EC-1 (Valid):** "Player performs a valid game action (tile reveal, flag, special tile activation)"  
Representative Input: `handleLeftClick(1, 0, 0)` - Player 1 reveals a tile

**EC-2 (Invalid for this feature):** "Player attempts action when it's not their turn"  
Representative Input: `handleLeftClick(2, 0, 0)` when activePlayer = 1

**Specific Test Case Definition (for BB-03):**

**Selected Class:** `EC-1` (Valid Interaction)

**Input:** "Player 1 (active player) reveals a tile at position (0, 0)"

**Expected Output:**
- Action succeeds
- Active player changes from Player 1 to Player 2
- `getActivePlayerNum()` returns 2
- `getActivePlayer().getName()` returns "Bob"

**Pass Criteria:** The turn switches from Player 1 to Player 2 after successful action

---

## 3. Unit Testing

### Test ID: UT-03
**Description:** Comprehensive unit tests for GameBoard class functionality

**Target Class:** `GameBoard`

**Coverage Type:** Unit Testing

**Test Methods:**

1. **Board Creation:**
   - `testBoardCreation_Easy()` - Verifies Easy difficulty board (9x9, 10 mines)
   - `testBoardCreation_Medium()` - Verifies Medium difficulty board (13x13, 26 mines)
   - `testBoardCreation_Hard()` - Verifies Hard difficulty board (16x16, 44 mines)

2. **Tile Operations:**
   - `testGetTile_ValidPosition()` - Tile retrieval using getTile()
   - `testGetTile_InvalidPosition()` - Invalid position throws exception
   - `testIsValidPosition()` - Position validation

3. **Neighbor Calculation:**
   - `testNeighbors()` - Center position has 8 neighbors
   - `testNeighbors_Corner()` - Corner position has 3 neighbors
   - `testNeighbors_Edge()` - Edge position has 5 neighbors

4. **Flood Reveal:**
   - `testFloodReveal_EmptyTile()` - Flood reveal algorithm on empty tile

5. **Flag Operations:**
   - `testToggleFlag_HiddenTile()` - Flag toggling on hidden tile
   - `testToggleFlag_Unflag()` - Flag toggling off (unflag)
   - `testToggleFlag_RevealedTile()` - Flag toggling on revealed tile (should fail)

6. **Mine and Flag Tracking:**
   - `testUpdateUnrevealedMineCount()` - Mine count tracking after mine reveal
   - `testRemainingFlags()` - Remaining flags tracking
   - `testCountAdjacentMines()` - Count adjacent mines

---

## 4. Edge Case Testing

### Test ID: OR-TEST-002
**Description:** Testing boundary conditions and edge cases for score and hearts management

**Target Class:** `ScoreLifeManager`

**Coverage Type:** Edge Case Testing

### Test Case 1: 0 Hearts Game Over

**Input:** `removeHearts(10)` - Remove all hearts until reaching 0

**Expected Output:** `isOutOfHearts()` returns `true`. Game over condition triggered.

**Test Method:** `testZeroHearts_GameOver()`

### Test Case 2: Hearts Cannot Go Below 0

**Input:** `removeHearts(5)` then `removeHearts(10)` - Attempt to remove more hearts than available

**Expected Output:** Hearts stay at 0, no negative values. `isOutOfHearts()` returns `true`.

**Test Method:** `testHeartsFloor_ZeroMinimum()`

### Test Case 3: 10 Hearts Cap Enforcement

**Input:** `addHearts(5)` when already at 10 hearts (Easy difficulty)

**Expected Output:** Hearts capped at 10, excess 5 hearts converted to points: 5 * 5 (Easy rate) = 25 points added to score.

**Test Method:** `testHeartsCap_TenMaximum()`

### Test Case 4: Hearts Cap with Different Difficulty Conversion Rates

**Input:** 
- Easy: `addHearts(3)` when at 10 hearts (excess 3)
- Medium: `addHearts(3)` when at 8 hearts (excess 1)
- Hard: `addHearts(5)` when at 6 hearts (excess 1)

**Expected Output:**
- Easy: Hearts capped at 10, excess 3 * 5 = 15 points
- Medium: Hearts capped at 10, excess 1 * 8 = 8 points
- Hard: Hearts capped at 10, excess 1 * 12 = 12 points

**Test Method:** `testHeartsCap_AllDifficulties()`

### Test Case 5: Score Floor (≥0) Enforcement

**Input:** `addPoints(10)` then `addPoints(-15)` - Attempt to reduce score below 0

**Expected Output:** Score stays at 0, deficit of 5 points converts to heart loss: ceil(5/5) = 1 heart lost (Easy difficulty).

**Test Method:** `testScoreFloor_ZeroMinimum()`

### Test Case 6: Large Deficit Conversion

**Input:** `addPoints(10)` then `addPoints(-30)` - Large deficit of 20 points

**Expected Output:** Score at 0, ceil(20/5) = 4 hearts lost (Easy difficulty).

**Test Method:** `testScoreFloor_LargeDeficit()`

**Additional Test Methods:**
- `testHeartsBoundary_ExactlyZero()` - Hearts can reach exactly 0
- `testHeartsBoundary_ExactlyTen()` - Hearts can reach exactly 10
- `testScoreFloor_AlreadyAtZero()` - Score stays at 0 when already at floor
- `testHeartsCap_MultipleOverflows()` - Multiple overflow conversions
- `testRemoveHearts_ZeroAmount()` - Edge case: removing 0 hearts
- `testAddHearts_ZeroAmount()` - Edge case: adding 0 hearts
- `testAddPoints_ZeroAmount()` - Edge case: adding 0 points

---

## 5. Acceptance Testing

### Acceptance Test: Surprise Tile Activation and Outcome Validation

**Requirements:** FR-SURP-001 to FR-SURP-005

**Test File:** `SurpriseTileAcceptanceTest.java`

#### Test Case 1: Complete Activation Flow

**Input:** 
- Player 1 has 20 points (sufficient for activation cost of 5)
- Player 1 clicks on a revealed Surprise tile

**Expected Output:**
- Activation cost (5 points) is deducted
- Random outcome is selected (positive or negative)
- Effect is applied (+1 heart + points OR -1 heart - points)
- Turn switches to Player 2
- Tile is marked as activated (cannot activate again)

**Pass Criteria:** All steps complete successfully, turn switches, tile activated

**Test Method:** `testSurpriseTileActivation_CompleteFlow()`

#### Test Case 2: Insufficient Points

**Input:** 
- Player has 3 points (insufficient for Easy cost of 5)
- Player attempts to activate Surprise tile

**Expected Output:**
- Activation fails with error message indicating insufficient points
- Error message: "Insufficient points (Need 5)" or similar
- No cost deducted
- Score remains unchanged
- Tile remains unactivated
- Turn does not switch

**Pass Criteria:** Activation rejected, error message displayed, no state changes

**Test Method:** `testSurpriseTileActivation_InsufficientPoints()`

#### Test Case 3: 50/50 Random Outcome Distribution

**Input:** Multiple Surprise tile activations with sufficient points

**Expected Output:**
- Approximately 50% positive outcomes (+1 heart, +points)
- Approximately 50% negative outcomes (-1 heart, -points)
- Both outcome types occur

**Pass Criteria:** Outcomes are random, both types occur

**Test Method:** `testSurpriseTileActivation_RandomOutcomeDistribution()`

**Additional Test Methods:**
- `testSurpriseTileActivation_PositiveOutcome()` - Positive outcome application
- `testSurpriseTileActivation_NegativeOutcome()` - Negative outcome application
- `testSurpriseTileActivation_OneTimeOnly()` - Tile cannot be activated twice
- `testSurpriseTileActivation_CostPerDifficulty()` - Cost varies by difficulty

---

### Acceptance Test: Activation Cost Deduction and Insufficient Points Handling

**Requirements:** FR-SCORE-007, FR-UI-010

**Test File:** `ActivationCostAcceptanceTest.java`

#### Test Case 1: Question Tile Activation Cost - Easy Difficulty

**Input:** 
- Game difficulty: Easy
- Player has 20 points (sufficient for cost of 5)
- Player activates Question tile

**Expected Output:**
- Activation cost of 5 points is deducted before question display
- Score decreases by exactly 5 points
- Activation proceeds successfully

**Pass Criteria:** Cost deducted correctly, activation succeeds

**Test Method:** `testQuestionTileActivationCost_Easy()`

#### Test Case 2: Activation Cost Per Difficulty

**Input:** Activation on Easy, Medium, Hard difficulties

**Expected Output:**
- Easy: 5 points cost deducted
- Medium: 8 points cost deducted
- Hard: 12 points cost deducted

**Pass Criteria:** Correct cost deducted per difficulty

**Test Methods:**
- `testQuestionTileActivationCost_Easy()`
- `testQuestionTileActivationCost_Medium()`
- `testQuestionTileActivationCost_Hard()`
- `testSurpriseTileActivationCost_AllDifficulties()`

#### Test Case 3: Insufficient Points - Question Tile

**Input:** 
- Player has 3 points (insufficient for Easy cost of 5)
- Player attempts to activate Question tile

**Expected Output:**
- Activation fails with error message indicating insufficient points
- Error message: "Insufficient points (Need 5)" or similar
- No cost deducted
- Score remains unchanged
- Tile remains unactivated

**Pass Criteria:** Activation rejected, error message displayed, no state changes

**Test Method:** `testInsufficientPoints_QuestionTile()`

#### Test Case 4: Insufficient Points Error Message Clarity

**Input:** Attempt activation with insufficient points

**Expected Output:**
- Error message clearly states insufficient points
- Error message indicates required amount
- Message is user-friendly and actionable
- Message contains keywords: "Insufficient", "Need", or "points"

**Pass Criteria:** Error message is clear and informative

**Test Method:** `testInsufficientPoints_ErrorMessageClarity()`

**Additional Test Methods:**
- `testInsufficientPoints_SurpriseTile()` - Surprise tile insufficient points
- `testCostDeduction_Timing()` - Cost deducted before effect application
- `testCostDeduction_ExactAmount()` - Exact cost amount deducted
- `testInsufficientPoints_BoundaryCondition()` - Boundary: exactly (cost - 1) points
- `testSufficientPoints_BoundaryCondition()` - Boundary: exactly the cost
- `testCostDeduction_PreventNegativeScore()` - Score never goes negative

---

### Acceptance Test: Question Tile Full Activation Flow Validation

**Requirements:** FR-QUEST-001 to FR-QUEST-006

**Test File:** `QuestionTileAcceptanceTest.java`

#### Test Case 1: Complete Activation Flow with Correct Answer

**Input:**
- Player 1 has 20 points (sufficient for activation cost)
- Player 1 clicks on revealed Question tile
- Question is selected from bank (e.g., "What is 2+2?" with options ["3", "4", "5", "6"], correct answer: 2)
- Player submits correct answer (answerIndex = 2)

**Expected Output:**
- Activation cost deducted (Easy: 5 points)
- Question displayed with 4 options
- Correct answer recorded
- Outcome applied per scoring table (e.g., Easy/Easy: +3pts, +1 life)
- Turn switches to Player 2
- Tile marked as activated

**Pass Criteria:** All steps complete successfully, correct outcome applied

**Test Method:** `testQuestionTileActivation_CompleteFlowCorrectAnswer()`

#### Test Case 2: Complete Activation Flow with Incorrect Answer

**Input:** Player submits incorrect answer (answerIndex = 1 when correct is 2)

**Expected Output:**
- Cost deducted
- Incorrect answer recorded
- Penalty outcome applied per scoring table (e.g., Easy/Easy incorrect: -3pts OR nothing, 50/50)
- Turn switches

**Pass Criteria:** Incorrect answer handled correctly, penalty applied

**Test Method:** `testQuestionTileActivation_CompleteFlowIncorrectAnswer()`

#### Test Case 3: Question Selection from Bank

**Input:** Request random question from bank

**Expected Output:**
- Question is selected from available questions
- Question has 4 options
- Question has valid difficulty level (Easy, Intermediate, Hard, Expert)
- Question prompt is not empty

**Pass Criteria:** Valid question returned from bank

**Test Method:** `testQuestionSelection_FromBank()`

#### Test Case 4: Question Response Scoring Table - Easy Game, Easy Question, Correct

**Input:** Easy game difficulty, Easy question, correct answer

**Expected Output:**
- +3 points
- +1 life
- No special effect

**Pass Criteria:** Outcome matches scoring table

**Test Method:** `testQuestionScoring_EasyGameEasyQuestionCorrect()`

#### Test Case 5: Question Response Scoring Table - Easy Game, Intermediate Question, Correct

**Input:** Easy game difficulty, Intermediate question, correct answer

**Expected Output:**
- +6 points
- Reveal mine special effect

**Pass Criteria:** Outcome matches scoring table

**Test Method:** `testQuestionScoring_EasyGameIntermediateQuestionCorrect()`

#### Test Case 6: Question Response Scoring Table - Easy Game, Hard Question, Correct

**Input:** Easy game difficulty, Hard question, correct answer

**Expected Output:**
- +10 points
- Reveal 3x3 area special effect

**Pass Criteria:** Outcome matches scoring table

**Test Method:** `testQuestionScoring_EasyGameHardQuestionCorrect()`

#### Test Case 7: Question Response Scoring Table - Easy Game, Expert Question, Correct

**Input:** Easy game difficulty, Expert question, correct answer

**Expected Output:**
- +15 points
- +2 lives

**Pass Criteria:** Outcome matches scoring table

**Test Method:** `testQuestionScoring_EasyGameExpertQuestionCorrect()`

#### Test Case 8: Question Response Scoring Table - Medium Game, Easy Question, Correct

**Input:** Medium game difficulty, Easy question, correct answer

**Expected Output:**
- +8 points
- +1 life

**Pass Criteria:** Outcome matches scoring table

**Test Method:** `testQuestionScoring_MediumGameEasyQuestionCorrect()`

#### Test Case 9: Question Response Scoring Table - Hard Game, Expert Question, Correct

**Input:** Hard game difficulty, Expert question, correct answer

**Expected Output:**
- +40 points
- +3 lives

**Pass Criteria:** Outcome matches scoring table

**Test Method:** `testQuestionScoring_HardGameExpertQuestionCorrect()`

#### Test Case 10: Question Response Scoring Table - Incorrect Answers

**Input:** Various game/question combinations with incorrect answers

**Expected Output:**
- Penalties applied per scoring table
- Some combinations have 50/50 chance (no penalty OR penalty)

**Pass Criteria:** Penalties match scoring table

**Test Method:** `testQuestionScoring_IncorrectAnswers()`

**Additional Test Methods:**
- `testQuestionTileActivation_InsufficientPoints()` - Insufficient points prevents activation
- `testQuestionTileActivation_OneTimeOnly()` - Tile cannot be activated twice
- `testAnswerValidation_CorrectAnswer()` - Correct answer detection
- `testAnswerValidation_AllOptionsAccessible()` - All four options accessible

---

## Summary

**Total Test Files Created:** 7

**Total Test Methods:** 50+

**Requirements Covered:**
- FR-QUEST-001 to FR-QUEST-006 (Question tiles)
- FR-SURP-001 to FR-SURP-005 (Surprise tiles)
- FR-SCORE-007 (Activation costs)
- FR-UI-010 (Error notifications)
- FR-TURN-003 (Turn switching)
- OR-TEST-001 (Unit tests)
- OR-TEST-002 (Edge cases)

**Test Types:**
- White-Box Tests: 1 (WB-03)
- Black-Box Tests: 1 (BB-03)
- Unit Tests: 1 (UT-03)
- Edge Case Tests: 1 (OR-TEST-002)
- Acceptance Tests: 3 (Surprise Tile, Activation Cost, Question Tile)

**Coverage:**
- Statement Coverage (White-Box)
- Path Coverage (White-Box)
- Equivalence Class Partitioning (Black-Box)
- Boundary Value Testing (Edge Cases)
- End-to-End User Flow Testing (Acceptance)

---

**Author:** Maksim Averman  
**Iteration:** Iteration 2  
**Date:** 2025
