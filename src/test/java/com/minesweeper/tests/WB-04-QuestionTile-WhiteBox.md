# White-Box Testing Report

## Test ID: WB-04

**Developer:** Arbel Askayo  
**Date:** Iteration 2  
**Target Method:** `QuestionTile.activate()`  
**Coverage Type:** Path Coverage (כיסוי מסלולים)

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
public boolean activate() {              // Node 1: Entry
    if (!activated) {                    // Node 2: Decision
        activated = true;                // Node 3: Set state
        return true;                     // Node 4: Return true
    }
    return false;                        // Node 5: Return false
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
      [True]             [False]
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

## 5. Paths Identified

| Path | Nodes Traversed | Condition | Description |
|------|-----------------|-----------|-------------|
| **Path 1** | 1 → 2 → 3 → 4 → 6 | `!activated` = TRUE | First activation succeeds |
| **Path 2** | 1 → 2 → 5 → 6 | `!activated` = FALSE | Already activated, fails |

**Total Paths:** 2

---

## 6. Test Case Definition

### Test Case: First Activation (Path 1)

| Attribute | Value |
|-----------|-------|
| **Test ID** | WB-04-1 |
| **Input** | `tile.activate()` on new (unactivated) tile |
| **Initial State** | `activated = false` |
| **Expected Output** | `true` |
| **Final State** | `activated = true` |
| **Path Covered** | Path 1: 1 → 2 → 3 → 4 → 6 |

---

## 7. JUnit Test Implementation

```java
@Test
@DisplayName("First activation should succeed and return true")
public void testFirstActivationSucceeds() {
    // Path 1: Node 1 -> Node 2 -> Node 3 -> Node 4 -> Node 6
    QuestionTile tile = new QuestionTile(0, 0);
    
    boolean result = tile.activate();
    
    assertTrue(result, "First activation should return true");
    assertTrue(tile.isActivated(), "Tile should be activated after first call");
}
```

---

## 8. Test Result

| Test ID | Description | Expected | Actual | Result |
|---------|-------------|----------|--------|--------|
| WB-04-1 | First activation on unactivated tile | return `true` | `true` | ✅ PASS |

---

## 9. Conclusion

The test case covers Path 1 of `QuestionTile.activate()`:
- ✅ First call on unactivated tile returns `true`
- ✅ State changes from `activated = false` to `activated = true`
- ✅ Path 1 (1 → 2 → 3 → 4 → 6) successfully tested
