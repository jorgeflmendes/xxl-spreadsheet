# Architecture

## Formula evaluation

```text
Spreadsheet.createContent
        |
        v
      Parser
        |
        +--> Literal
        +--> Reference ------> target Cell
        +--> BinaryFunction -> two Content arguments
        `--> IntervalFunction -> CellRange
```

Every content type exposes a common `getValue()` contract. Binary functions
evaluate their arguments on demand. Interval functions cache their last result
and recompute only after their observed range reports a mutation.

## Dependency invalidation

1. An interval function registers an `IntervalFunctionArgObserver` on each cell
   in its range.
2. `Cell.setContent` or `Cell.clear` notifies registered observers.
3. The observer marks the interval function as modified.
4. The next `getValue()` recomputes and caches the result.
5. Replacing a formula calls `prepareForRemove()` so stale observers are
   detached.

References redirect downstream observers to their target cell, allowing
dependency notifications to pass through a reference.

## Workbook lifecycle

`Calculator` owns the active user and spreadsheet. It can import the text
format, save a compressed workbook, and restore it. Deserialization rejects
classes outside the engine and selected Java collections, and applies depth,
object-reference, and byte limits.

## Clipboard

The clipboard stores a normalized one-dimensional snapshot plus the original
range orientation. Pasting into a singular destination expands in that
orientation; pasting into a range requires a compatible size.

## Legacy UI boundary

The original command UI under `legacy-ui/` depends on the course-provided
`pt.tecnico.uilib` package. It is retained as historical context but excluded
from the Maven build. The core and demonstration CLI have no dependency on it.
