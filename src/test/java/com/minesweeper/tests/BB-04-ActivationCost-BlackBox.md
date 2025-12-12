# Black-Box Testing Report

## Test ID: BB-04

**Developer:** Arbel Askayo  
**Date:** Iteration 2  
**Feature:** Activation Cost Validation  
**Requirement:** FR-SCORE-007, FR-QUEST-002

---

## 1. Description

Verify that the system correctly validates activation cost before allowing Question/Surprise tile activation. When the player has insufficient points, the system should display a warning and block the activation.

---

## 2. Requirement

**FR-SCORE-007 (P1):** "Special tile activation shall deduct cost per difficulty: Easy=5, Medium=8, Hard=12 points."

**FR-QUEST-002 (P1):** "The system shall verify sufficient score to cover activation cost before proceeding; cancel with message if insufficient."

---

## 3. Equivalence Class Partitioning (ECP)

| Class ID | Description | Type | Representative Value |
|----------|-------------|------|---------------------|
| **EC-1** | Points > Activation Cost | Valid | currentPoints=10, cost=5 |
| **EC-2** | Points = Activation Cost | Valid (Boundary) | currentPoints=5, cost=5 |
| **EC-3** | Points < Activation Cost | Invalid | currentPoints=3, cost=5 |

---

## 4. Test Case Definition

### Test Case: Insufficient Points (EC-3 - Invalid Class)

| Attribute | Value |
|-----------|-------|
| **Test ID** | BB-04-1 |
| **Selected Class** | EC-3 (Invalid) |
| **Game Difficulty** | Easy |
| **Current Points** | 3 |
| **Activation Cost** | 5 |
| **Input** | Click on revealed Question tile to attempt activation |
| **Expected Output** | Warning dialog displayed: "Insufficient points" |
| **Pass Criteria** | Dialog shown, points unchanged (3), tile NOT activated, turn NOT switched |

---

## 5. Manual Test Procedure

1. **Launch game:** `mvn javafx:run`
2. **New Game:** Click "New Game" → Select "Easy" difficulty → Enter names → Start
3. **Reduce points:** Flag non-mine tiles (right-click) to lose points until score < 5
4. **Find Question Tile:** Left-click tiles until you reveal a "?" tile
5. **Attempt activation:** Click on the revealed "?" tile
6. **Verify:** Warning dialog appears with insufficient points message
7. **Confirm no change:** Points unchanged, tile not activated, turn not switched

---

## 6. Screenshot (Expected UI)

<img width="356" height="194" alt="Insufficient Points Dialog" src="https://github.com/user-attachments/assets/d4c8c5b4-3fb5-4c5a-a469-60ff08153aeb" />

---

## 7. Test Result

| Test ID | EC Class | Points | Cost | Expected | Actual | Result |
|---------|----------|--------|------|----------|--------|--------|
| BB-04-1 | EC-3 (Invalid) | 3 | 5 | Warning shown, blocked | Warning shown, blocked | ✅ PASS |

---

## 8. Conclusion

The test case validates the invalid equivalence class (EC-3):
- ✅ System correctly detects insufficient points (3 < 5)
- ✅ Warning dialog displayed to user
- ✅ Activation blocked - tile remains unactivated
- ✅ Points unchanged after failed attempt
- ✅ Requirement FR-QUEST-002 satisfied
