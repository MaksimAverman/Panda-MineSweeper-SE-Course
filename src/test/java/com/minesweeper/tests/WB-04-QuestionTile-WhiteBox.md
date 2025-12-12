# White-Box Testing Report

## Test ID: WB-04

**Developer:** Arbel Askayo  
**Date:** Iteration 2  
**Target Method:** `QuestionTile.activate()`  
**Coverage Type:** Branch Coverage (כיסוי מעברים)

---

## 1. Description

Verifying the activation logic in `QuestionTile` which enforces once-only activation. The method should return `true` on first activation and `false` on subsequent attempts.

---

## 2. Target Method

**Class:** `com.minesweeper.model.tile.QuestionTile`  
**Method:** `activate()`

---

## 3. Code Snippet (Logic Representation)

```java
// Logic from QuestionTile.activate() matches actual code structure
public boolean activate() {              // Node 1: Entry
    if (!activated) {                    // Node 2: Decision
        activated = true;                // Node 3: True Branch - Set state
        return true;                     // Node 4: Return true
    }
    return false;                        // Node 5: False Branch - Return false
}                                        // Node 6: End
```

---

## 4. Control Flow Graph (CFG)

```
        ┌─────────────────────┐
        │  Node 1: Entry      │
        │  activate()         │
        └──────────┬──────────┘
                   │
                   ▼
        ┌─────────────────────┐
        │  Node 2: Decision   │
        │  if (!activated)    │
        └──────────┬──────────┘
                   │
         ┌─────────┴─────────┐
         │                   │
    [True: !activated]  [False: activated]
         │                   │
         ▼                   ▼
┌─────────────────┐   ┌─────────────────┐
│  Node 3:        │   │  Node 5:        │
│  activated=true │   │  return false   │
└────────┬────────┘   └────────┬────────┘
         │                     │
         ▼                     │
┌─────────────────┐            │
│  Node 4:        │            │
│  return true    │            │
└────────┬────────┘            │
         │                     │
         └──────────┬──────────┘
                    ▼
        ┌─────────────────────┐
        │  Node 6: End        │
        └─────────────────────┘
```

---

## 5. Coverage Type: Branch Coverage

**Branches to Cover:**
- **Branch 1 (True):** `!activated` is TRUE → Execute Node 3 → Node 4
- **Branch 2 (False):** `!activated` is FALSE → Execute Node 5

**All Branches:** 2 branches total

---

## 6. Transitions Covered

| Transition | From | To | Condition |
|------------|------|-----|-----------|
| T1 | Node 1 | Node 2 | Entry → Decision |
| T2 | Node 2 | Node 3 | !activated = true |
| T3 | Node 3 | Node 4 | Set state → Return true |
| T4 | Node 4 | Node 6 | Return → End |
| T5 | Node 2 | Node 5 | !activated = false |
| T6 | Node 5 | Node 6 | Return → End |

---

## 7. Test Case Definition

### Test Case 1: First Activation (True Branch)

| Attribute | Value |
|-----------|-------|
| **Input** | `tile.activate()` on new (unactivated) tile |
| **Initial State** | `activated = false` |
| **Expected Output** | `true` |
| **Final State** | `activated = true` |
| **Path in Graph** | 1 → 2 → 3 → 4 → 6 |
| **Edges Selected** | T1, T2, T3, T4 |
| **Branch Covered** | TRUE branch |

### Test Case 2: Second Activation (False Branch)

| Attribute | Value |
|-----------|-------|
| **Input** | `tile.activate()` on already activated tile |
| **Initial State** | `activated = true` |
| **Expected Output** | `false` |
| **Final State** | `activated = true` (unchanged) |
| **Path in Graph** | 1 → 2 → 5 → 6 |
| **Edges Selected** | T1, T5, T6 |
| **Branch Covered** | FALSE branch |

---

## 8. JUnit Test Implementation

```java
@Test
@DisplayName("First activation should succeed and return true")
public void testFirstActivationSucceeds() {
    // Path: Node 1 -> Node 2 (Decision: !activated = true) -> Node 3 -> Node 4
    QuestionTile tile = new QuestionTile(0, 0);
    
    boolean result = tile.activate();
    
    assertTrue(result, "First activation should return true");
    assertTrue(tile.isActivated(), "Tile should be activated after first call");
}

@Test
@DisplayName("Second activation should fail and return false")
public void testSecondActivationFails() {
    QuestionTile tile = new QuestionTile(0, 0);
    tile.activate(); // First activation
    
    // Path: Node 1 -> Node 2 (Decision: !activated = false) -> Node 5
    boolean result = tile.activate();
    
    assertFalse(result, "Second activation should return false");
    assertTrue(tile.isActivated(), "Tile should still be activated");
}
```

---

## 9. Coverage Analysis

| Metric | Value | Percentage |
|--------|-------|------------|
| **Branches Covered** | 2/2 | 100% |
| **Statements Covered** | 5/5 | 100% |
| **Paths Covered** | 2/2 | 100% |

---

## 10. Test Results

| Test ID | Description | Expected | Actual | Result |
|---------|-------------|----------|--------|--------|
| WB-04-1 | First activation | return true | true | ✅ PASS |
| WB-04-2 | Second activation | return false | false | ✅ PASS |

---

## 11. Conclusion

The `QuestionTile.activate()` method correctly implements once-only activation:
- ✅ First call returns `true` and sets state to activated
- ✅ Subsequent calls return `false` without changing state
- ✅ 100% branch coverage achieved
- ✅ All paths tested

