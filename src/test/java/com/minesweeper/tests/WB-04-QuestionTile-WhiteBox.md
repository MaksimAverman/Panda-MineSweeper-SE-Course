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

## 5. Branches Identified

| Branch | Condition | Path |
|--------|-----------|------|
| TRUE Branch | `!activated` is TRUE | 1 → 2 → 3 → 4 → 6 |
| FALSE Branch | `!activated` is FALSE | 1 → 2 → 5 → 6 |

---

## 6. Test Case Definition

### Test Case: First Activation (TRUE Branch)

| Attribute | Value |
|-----------|-------|
| **Test ID** | WB-04-1 |
| **Input** | `tile.activate()` on new (unactivated) tile |
| **Initial State** | `activated = false` |
| **Expected Output** | `true` |
| **Final State** | `activated = true` |
| **Path in Graph** | 1 → 2 → 3 → 4 → 6 |
| **Branch Covered** | TRUE branch |

---

## 7. JUnit Test Implementation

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
```

---

## 8. Test Result

| Test ID | Description | Expected | Actual | Result |
|---------|-------------|----------|--------|--------|
| WB-04-1 | First activation on unactivated tile | return `true` | `true` | ✅ PASS |

---

## 9. Conclusion

The test case covers the TRUE branch of `QuestionTile.activate()`:
- ✅ First call on unactivated tile returns `true`
- ✅ State changes from `activated = false` to `activated = true`
- ✅ Path 1 → 2 → 3 → 4 → 6 successfully tested
