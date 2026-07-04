# XXL Spreadsheet Architecture

This document describes the maintained spreadsheet engine under
`src/main/java/xxl`. The original `po-uilib` interface is isolated under
`legacy-ui/` and is not part of the Maven build.

## Design Goals

The engine is organized around five goals:

1. Keep workbook lifecycle separate from cell and formula behavior.
2. Represent every cell value through one polymorphic `Content` hierarchy.
3. Make references and range formulas react to cell mutations.
4. Keep parsing and serialization at the system boundary.
5. Preserve the original assignment semantics while making the core
   reproducible and testable without course dependencies.

## System Context

```mermaid
flowchart LR
    USER["Developer / API consumer"] --> DEMO["SpreadsheetDemo"]
    DEMO --> CORE["XXL core engine"]

    TEXT["UTF-8 workbook text"] --> CORE
    CORE --> SAVE["Compressed .xxl workbook"]
    SAVE --> CORE

    LEGACY["Legacy menu UI<br/>requires po-uilib"] -. "excluded from Maven build" .-> CORE
```

The maintained public surface has no runtime dependencies. Consumers interact
with `Calculator` for workbook lifecycle or directly with `Spreadsheet` for
cell operations. `SpreadsheetDemo` is only a small executable example.

## Component Responsibilities

```mermaid
flowchart TB
    subgraph Lifecycle["Workbook lifecycle"]
        CALC["Calculator"]
        USER["User"]
        IO["Import / save / load"]
    end

    subgraph Domain["Spreadsheet domain"]
        SHEET["Spreadsheet"]
        STORE["CellCollection / CellArray"]
        CELL["Cell"]
        CLIP["Clipboard / CutBuffer"]
        RANGE["CellRange hierarchy"]
    end

    subgraph Expressions["Expression model"]
        PARSER["Parser"]
        CONTENT["Content"]
        LIT["Literal hierarchy"]
        REF["Reference"]
        FUNC["Function hierarchy"]
    end

    subgraph Support["Cross-cutting behavior"]
        OBS["Observer"]
        VIS["ContentVisitor"]
        ERR["Domain exceptions"]
    end

    CALC --> USER
    CALC --> SHEET
    CALC --> IO
    IO --> PARSER
    SHEET --> PARSER
    SHEET --> STORE
    SHEET --> CLIP
    STORE --> CELL
    CLIP --> RANGE
    RANGE --> CELL
    PARSER --> CONTENT
    CELL --> CONTENT
    CONTENT --> LIT
    CONTENT --> REF
    CONTENT --> FUNC
    REF --> CELL
    FUNC --> RANGE
    CELL --> OBS
    FUNC --> OBS
    SHEET --> VIS
    PARSER --> ERR
```

| Component | Responsibility | Important boundary |
| --- | --- | --- |
| `Calculator` | Active user, active spreadsheet, import, save, and load | Does not implement formula semantics |
| `Spreadsheet` | Public domain facade, mutation state, search, ranges, clipboard | Does not parse files directly |
| `CellArray` | Lazy, one-based cell storage | Rejects coordinates outside workbook dimensions |
| `Cell` | Owns `Content` and mutation observers | Detaches old content before replacement |
| `Parser` | Converts text into domain objects | Rejects malformed or out-of-bounds input |
| `Content` | Common value, rendering, visitor, and observer contract | Subtypes decide supported representations |
| `CellRange` | Ordered one-dimensional cell selection | Rectangular two-dimensional ranges are unsupported |
| `Clipboard` | Normalizes and transfers range contents | Paste requires a singular destination or matching size |

## Domain Model

```mermaid
classDiagram
    class Calculator {
        -Set~User~ users
        -User currentUser
        -Spreadsheet currentSpreadsheet
        -String linkedFilename
        +createSpreadsheet(rows, columns) Spreadsheet
        +importFile(filename)
        +saveAs(filename)
        +load(filename)
    }

    class Spreadsheet {
        -int rows
        -int columns
        -CellCollection cells
        -Clipboard clipboard
        -boolean modified
        +createContent(specification) Content
        +createRange(specification) CellRange
        +insertContent(row, column, content)
        +searchValue(value) List~Cell~
        +searchFunction(name) List~Cell~
    }

    class Cell {
        -int row
        -int column
        -Content content
        -List~Observer~ observers
        +setContent(content)
        +clear() boolean
        +notifyObservers()
    }

    class Content {
        <<abstract>>
        +getValue() Literal
        +asInt() int
        +asString() String
        +redirectObservers(observer)
        +prepareForRemove()
        +accept(visitor)
    }

    class Literal
    class IntegerLiteral
    class StringLiteral
    class ErrorLiteral
    class Reference {
        -Cell target
    }
    class Function {
        <<abstract>>
        -String name
    }
    class BinaryFunction {
        -Content[2] arguments
    }
    class IntervalFunction {
        -CellRange argument
        -Literal cachedResult
        -boolean argumentModified
        -Observer rangeObserver
    }
    class CellRange {
        <<abstract>>
        -Spreadsheet spreadsheet
        -coordinates
    }
    class HorizontalCellRange
    class VerticalCellRange
    class SingularCellRange

    Calculator "1" --> "0..1" Spreadsheet
    Spreadsheet "1" *-- "0..*" Cell
    Cell "1" --> "0..1" Content
    Content <|-- Literal
    Literal <|-- IntegerLiteral
    Literal <|-- StringLiteral
    Literal <|-- ErrorLiteral
    Content <|-- Reference
    Content <|-- Function
    Function <|-- BinaryFunction
    Function <|-- IntervalFunction
    Reference --> Cell : resolves
    IntervalFunction --> CellRange : observes
    CellRange <|-- HorizontalCellRange
    CellRange <|-- VerticalCellRange
    CellRange <|-- SingularCellRange
    CellRange --> Cell : selects
```

The field names in the diagram are conceptual; the source retains some
underscore-prefixed names for serialized compatibility with the original
project.

## Parsing Model

`Spreadsheet.createContent` creates a parser bound to the current spreadsheet.
The parser builds domain objects directly; there is no intermediate AST.

```mermaid
flowchart TD
    INPUT["Content specification"] --> EMPTY{"Null or empty?"}
    EMPTY -- "yes" --> REJECT["UnrecognizedEntryException"]
    EMPTY -- "no" --> PREFIX{"Starts with '='?"}

    PREFIX -- "no" --> LITERAL{"Starts with apostrophe?"}
    LITERAL -- "yes" --> STRING["StringLiteral"]
    LITERAL -- "no" --> INTEGER["IntegerLiteral or rejection"]

    PREFIX -- "yes" --> CALL{"Contains '('?"}
    CALL -- "no" --> REFERENCE["Parse row;column → Reference"]
    CALL -- "yes" --> ARGS{"Contains comma?"}
    ARGS -- "yes" --> BINARY["Binary function"]
    ARGS -- "no" --> INTERVAL["Range function"]
```

### Supported grammar

```text
content          := integer | string | "=" expression
string           := "'" characters
expression       := reference | binary-call | interval-call
reference        := row ";" column
binary-call      := binary-name "(" argument "," argument ")"
interval-call    := interval-name "(" range ")"
argument         := integer | string | reference
range            := reference | reference ":" reference
binary-name      := ADD | SUB | MUL | DIV
interval-name    := AVERAGE | PRODUCT | CONCAT | COALESCE
```

Nested function calls are intentionally unsupported. Coordinates are
one-based. Range construction accepts reversed endpoints and normalizes their
order, but only singular, horizontal, and vertical ranges are valid.

## Formula Evaluation

### Binary functions

Binary functions keep two `Content` arguments and evaluate on demand.

```mermaid
sequenceDiagram
    participant Client
    participant Binary as BinaryFunction
    participant Left as Left Content
    participant Right as Right Content

    Client->>Binary: getValue()
    Binary->>Left: asInt() / asString()
    Left-->>Binary: typed value or error
    Binary->>Right: asInt() / asString()
    Right-->>Binary: typed value or error
    Binary-->>Client: computed Literal
```

Arithmetic functions produce `IntegerLiteral`; incompatible arguments or
division by zero produce `ErrorLiteral`. Binary results are not cached.

### Interval functions

Interval functions cache their last `Literal`. They recompute only when their
range observer marks the argument as modified.

```mermaid
stateDiagram-v2
    [*] --> Dirty: function created
    Dirty --> Clean: getValue() computes and caches
    Clean --> Clean: getValue() returns cache
    Clean --> Dirty: observed cell changes
    Dirty --> Dirty: additional changes
    Clean --> [*]: formula removed / observers detached
    Dirty --> [*]: formula removed / observers detached
```

This is invalidation-based recomputation, not eager propagation: changing a
cell marks dependent interval functions dirty, while actual calculation is
deferred until their value is requested.

## Reactive Dependency Flow

```mermaid
sequenceDiagram
    participant API as Spreadsheet API
    participant Cell
    participant Old as Previous Content
    participant Observer as IntervalFunctionArgObserver
    participant Formula as IntervalFunction

    API->>Cell: setContent(newContent)
    alt previous content exists
        Cell->>Old: prepareForRemove()
        Old-->>Cell: detach owned observers
    end
    Cell->>Cell: replace content
    Cell->>Observer: update()
    Observer->>Formula: setModifiedState(true)
    Note over Formula: cached value is now stale
```

`Reference.redirectObservers` registers downstream observers on its target
cell. This allows an interval or formula dependency to receive notifications
through a reference instead of polling.

### Observer ownership rules

- A `Cell` owns the collection of observers registered on it.
- Duplicate observer registration is ignored.
- `IntervalFunction` owns the observer installed on its argument range.
- `Cell.setContent` and `Cell.clear` call `prepareForRemove` before discarding
  content so owned observers do not remain attached.
- Notifications invalidate caches; they do not recursively evaluate formulas.

## Range and Clipboard Semantics

```mermaid
flowchart LR
    SOURCE["Source CellRange"] --> SNAPSHOT["CutBuffer<br/>normalized ordered cells"]
    SNAPSHOT --> MODE{"Destination"}
    MODE -- "single cell" --> EXPAND["Expand using source orientation"]
    MODE -- "same-size range" --> REPLACE["Replace cells in order"]
    MODE -- "incompatible range" --> NOOP["No mutation"]
```

Range order is deterministic:

- horizontal: left to right
- vertical: top to bottom
- singular: one cell

`copy` updates only the clipboard and does not mark the workbook modified.
`cut` clears the source and marks the workbook modified. A successful `paste`
marks it modified; an incompatible or empty paste does not.

The cut buffer creates normalized `Cell` wrappers while retaining the
underlying `Content` objects. It is therefore a domain snapshot for transfer,
not a deep serialized clone.

## Search and Visitor Flow

`Spreadsheet.searchValue` compares evaluated content values. Function search
uses `FunctionNameGetterVisitor` so the spreadsheet does not need subtype
checks:

```mermaid
flowchart LR
    SEARCH["searchFunction(name)"] --> ITERATE["Iterate initialized cells"]
    ITERATE --> ACCEPT["Content.accept(visitor)"]
    ACCEPT --> NAME["Visitor exposes function name or empty string"]
    NAME --> MATCH{"Contains query?"}
    MATCH -- "yes" --> RESULT["Add cell to result"]
    MATCH -- "no" --> ITERATE
```

## Workbook Persistence

```mermaid
sequenceDiagram
    participant Client
    participant Calculator
    participant Deflate as Deflater / Inflater stream
    participant ObjectIO as Object stream
    participant Filter as ObjectInputFilter

    Client->>Calculator: saveAs(path)
    Calculator->>Deflate: open compressed output
    Calculator->>ObjectIO: users, spreadsheet, current user
    ObjectIO-->>Client: workbook file

    Client->>Calculator: load(path)
    Calculator->>Deflate: open compressed input
    Calculator->>ObjectIO: create ObjectInputStream
    Calculator->>Filter: install allowlist and limits
    ObjectIO->>Filter: inspect every serialized class
    Filter-->>ObjectIO: allow / reject
    ObjectIO-->>Calculator: validated object graph
```

The loader permits engine classes plus required `java.lang` and `java.util`
types. It rejects other classes and enforces:

- maximum object depth: `64`
- maximum object references: `100,000`
- maximum stream size: `10 MiB`

This reduces the Java-serialization attack surface but does not make arbitrary
workbook files trustworthy. The supported policy remains: load files only from
trusted sources.

## State and Invariants

| Invariant | Enforcement |
| --- | --- |
| Rows and columns are positive | `Spreadsheet` constructor |
| Coordinates are one-based and within bounds | `CellArray.getCell` |
| Ranges are singular, horizontal, or vertical | `Spreadsheet.createRange` |
| Content specifications are non-empty | `Parser.parseContent` |
| Binary calls contain exactly two arguments | `Parser.parseBinaryFunction` |
| The modified flag reflects domain mutations | `Spreadsheet` mutation methods |
| Replaced interval formulas release observers | `Cell.setContent` / `prepareForRemove` |
| Deserialized classes stay within the allowlist | `Calculator.filterSerializedClass` |

Malformed input is translated into domain exceptions such as
`InvalidContentSpecificationException`, `InvalidFunctionException`,
`FailedCellRangeCreationException`, `ImportFileException`, or
`UnavailableFileException`.

## Extension Points

### Add a binary function

1. Extend `BinaryFunction`.
2. Implement `computeResult`.
3. Add the name to `Parser.parseBinaryFunction`.
4. Add evaluation, type-error, rendering, and reference tests.

### Add a range function

1. Extend `IntervalIntegerFunction` or `IntervalStringFunction`.
2. Implement `computeResult`.
3. Add the name to `Parser.parseIntervalFunction`.
4. Test cache invalidation when any argument cell changes.

### Add a content inspection

Extend `ContentVisitor` and implement `accept` behavior for `Literal`,
`Reference`, and `Function`. This avoids coupling spreadsheet operations to
concrete content subtypes.

### Add a storage representation

Implement the new representation at the `Calculator` boundary. Formula and cell
classes should not know whether a workbook is stored using Java serialization,
JSON, or another versioned format.

## Known Architectural Constraints

- The parser constructs domain objects directly and does not support nested
  expressions or operator precedence.
- There is no dependency graph or cycle detection.
- Mutation and evaluation are single-threaded; observer collections are not
  concurrency-safe.
- Cell storage is a fixed-size two-dimensional array.
- Java serialization couples persisted data to class structure and
  `serialVersionUID`.
- Clipboard content is not deeply cloned.
- The legacy UI is intentionally outside the maintained build boundary.

These constraints are explicit roadmap candidates rather than hidden
production guarantees.
