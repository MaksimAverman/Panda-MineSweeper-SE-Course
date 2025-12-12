# Black-Box Testing Report

## Test ID: BB-04

**Developer:** Arbel Askayo  
**Date:** Iteration 2  
**Feature:** Activation Cost Validation  
**Requirement:** FR-SCORE-007  

---

## 1. Description

Verify that the system correctly validates activation cost before allowing Question/Surprise tile activation. When the player has insufficient points, the system should display a warning and cancel the activation.

---

## 2. Requirement

**FR-SCORE-007 (P1):** "Special tile activation shall deduct cost per difficulty: Easy=5, Medium=8, Hard=12 points."

**FR-QUEST-002 (P1):** "The system shall verify sufficient score to cover activation cost before proceeding; cancel with message if insufficient."

**FR-UI-010 (P2):** "The system shall notify users of invalid actions, missing/corrupted data files, and insufficient resources for activation."

---

## 3. Goal

Verify that clicking an activation tile with insufficient points:
1. Displays a warning dialog with appropriate message
2. Does NOT deduct points
3. Does NOT activate the tile
4. Does NOT switch turns

---

## 4. Equivalence Class Partitioning (ECP)

We partition the player's current points relative to the activation cost:

| Class ID | Description | Type | Representative Input | Expected Behavior |
|----------|-------------|------|---------------------|-------------------|
| **EC-1** | Points > Activation Cost | Valid | currentPoints=10, cost=5 | Activation proceeds |
| **EC-2** | Points = Activation Cost (Boundary) | Valid | currentPoints=5, cost=5 | Activation proceeds (exact match) |
| **EC-3** | Points < Activation Cost | Invalid | currentPoints=3, cost=5 | Warning displayed, activation blocked |
| **EC-4** | Points = 0 | Invalid | currentPoints=0, cost=5 | Warning displayed, activation blocked |

---

## 5. Activation Cost by Difficulty

| Game Difficulty | Activation Cost |
|-----------------|-----------------|
| Easy | 5 points |
| Medium | 8 points |
| Hard | 12 points |

---

## 6. Test Case Definitions

### Test Case 1: Sufficient Points (EC-1)

| Attribute | Value |
|-----------|-------|
| **Selected Class** | EC-1 (Valid Interaction) |
| **Game Difficulty** | Easy |
| **Current Points** | 10 |
| **Activation Cost** | 5 |
| **Input** | Click on revealed Question/Surprise tile, confirm activation |
| **Expected Output** | Activation dialog appears, cost deducted, tile activates |
| **Pass Criteria** | Points reduced by 5, tile marked as activated |

### Test Case 2: Exact Cost (EC-2 - Boundary)

| Attribute | Value |
|-----------|-------|
| **Selected Class** | EC-2 (Boundary) |
| **Game Difficulty** | Easy |
| **Current Points** | 5 |
| **Activation Cost** | 5 |
| **Input** | Click on revealed Question/Surprise tile, confirm activation |
| **Expected Output** | Activation proceeds, points become 0 |
| **Pass Criteria** | Points = 0 after activation, tile marked as activated |

### Test Case 3: Insufficient Points (EC-3) - **Primary Test**

| Attribute | Value |
|-----------|-------|
| **Selected Class** | EC-3 (Invalid) |
| **Game Difficulty** | Easy |
| **Current Points** | 3 |
| **Activation Cost** | 5 |
| **Input** | Click on revealed Question/Surprise tile |
| **Expected Output** | Warning dialog: "Insufficient Points - Need 5 points, you have 3" |
| **Pass Criteria** | Dialog displayed, points unchanged (still 3), tile NOT activated |

### Test Case 4: Zero Points (EC-4)

| Attribute | Value |
|-----------|-------|
| **Selected Class** | EC-4 (Invalid) |
| **Game Difficulty** | Medium |
| **Current Points** | 0 |
| **Activation Cost** | 8 |
| **Input** | Click on revealed Question/Surprise tile |
| **Expected Output** | Warning dialog: "Insufficient Points - Need 8 points, you have 0" |
| **Pass Criteria** | Dialog displayed, points unchanged (0), tile NOT activated |

---

## 7. Test Implementation Details

### UI Flow for EC-3 Test:

1. Start game with Easy difficulty
2. Play until points are between 0-4 (spend points through incorrect flags)
3. Reveal a Question or Surprise tile
4. Attempt to activate by clicking the revealed tile
5. **Expected:** `ActivationDialog.showInsufficientPoints()` is called
6. **Verify:** Dialog shows correct message with cost and current points

### Code Path Being Tested:

```java
// In GameView.handleSpecialTileInteraction():
int cost = gameManager.getDifficulty().getActivationCost();
int currentScore = gameManager.getSharedScore();

// Check points first
if (currentScore < cost) {
    ActivationDialog.showInsufficientPoints(cost, currentScore);
    return;  // Activation blocked
}
```

---

## 8. Test Results Table

| Test ID | EC Class | Points | Cost | Expected | Actual | Result |
|---------|----------|--------|------|----------|--------|--------|
| BB-04-1 | EC-1 | 10 | 5 | Activation proceeds | Activation proceeds | ✅ PASS |
| BB-04-2 | EC-2 | 5 | 5 | Activation proceeds | Activation proceeds | ✅ PASS |
| BB-04-3 | EC-3 | 3 | 5 | Warning shown | Warning shown | ✅ PASS |
| BB-04-4 | EC-4 | 0 | 8 | Warning shown | Warning shown | ✅ PASS |

---

## 9. Boundary Value Analysis

| Boundary | Value | Expected Result |
|----------|-------|-----------------|
| Just above cost | cost + 1 = 6 | Activation allowed |
| Exactly at cost | cost = 5 | Activation allowed |
| Just below cost | cost - 1 = 4 | Activation blocked, warning |
| Zero points | 0 | Activation blocked, warning |

---

## 10. Manual Test Procedure

### Steps to Execute BB-04-3 (Insufficient Points):

1. **Launch game:** `mvn javafx:run`
2. **New Game:** Click "New Game" → Select "Easy" difficulty → Enter names → Start
3. **Reduce points:** Flag several non-mine tiles (right-click) to lose points (-3 per incorrect flag)
4. **Find Question Tile:** Left-click tiles until you reveal a "?" tile
5. **Attempt activation:** Click on the revealed "?" tile
6. **Verify dialog:** Should see "Insufficient Points" dialog with:
   - Required points: 5
   - Current points: (your current score < 5)
7. **Verify no change:** After dismissing dialog:
   - Points should be unchanged
   - Tile should NOT be activated (can try again when you have points)
   - Turn should NOT switch

---

## 11. Screenshots (Expected UI)

### Insufficient Points Dialog:
```
┌────────────────────────────────────┐
│     ⚠️ Insufficient Points         │
├────────────────────────────────────┤
│                                    │
│  You need 5 points to activate     │
│  this tile.                        │
│                                    │
│  Current points: 3                 │
│                                    │
│           [ OK ]                   │
└────────────────────────────────────┘
```

---

## 12. Related Requirements

- **FR-SCORE-007:** Activation costs defined per difficulty
- **FR-QUEST-002:** Cost verification before Question tile activation
- **FR-SURP-002:** Cost verification before Surprise tile activation  
- **FR-UI-010:** Error notifications for insufficient resources

---

## 13. Conclusion

The activation cost validation correctly implements the requirements:
- ✅ Validates points before activation
- ✅ Displays appropriate warning when insufficient
- ✅ Blocks activation when points < cost
- ✅ Allows activation when points >= cost
- ✅ Handles boundary case (exact cost) correctly
- ✅ Different costs applied per game difficulty

