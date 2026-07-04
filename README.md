# XXL Spreadsheet

> A Java spreadsheet engine with formula parsing, reactive cell references, range functions, clipboard operations, and persistent workbooks.

[![CI](https://github.com/jorgeflmendes/xxl-spreadsheet/actions/workflows/ci.yml/badge.svg)](https://github.com/jorgeflmendes/xxl-spreadsheet/actions/workflows/ci.yml)
[![Java 17](https://img.shields.io/badge/Java-17-blue)](https://adoptium.net/)
[![Maven](https://img.shields.io/badge/Build-Maven-C71A36)](https://maven.apache.org/)

XXL Spreadsheet is an object-oriented spreadsheet engine implemented without
external runtime dependencies. It parses literals, references, binary formulas,
and range formulas; propagates changes through observed dependencies; supports
copy, cut, and paste; and persists workbook state in a compressed format.

The project demonstrates domain modelling, parser design, polymorphic formula
evaluation, Observer and Visitor patterns, defensive input handling, automated
testing, and static analysis.

## Overview

Cells contain integer literals, string literals, references, or functions.
References resolve values from other cells, while interval functions observe
their argument ranges and invalidate cached results when a dependency changes.

Supported functions:

| Family | Functions |
| --- | --- |
| Binary arithmetic | `ADD`, `SUB`, `MUL`, `DIV` |
| Integer range | `AVERAGE`, `PRODUCT` |
| String range | `CONCAT`, `COALESCE` |

The engine also provides one-dimensional ranges, value and function search,
clipboard operations, multiple users, UTF-8 text import, and compressed
persistence.

## Academic Context

This project originated in the **Object-Oriented Programming** course unit at
**Instituto Superior Técnico, University of Lisbon**.

The original assignment focused on object-oriented modelling, inheritance,
polymorphism, design patterns, collections, exceptions, and persistence. This
repository reorganizes the resulting engine as a reproducible Maven project,
adds automated tests and static analysis, and separates the course-specific UI
from the standalone core.

## Key Features

- Formula parser with explicit validation and domain exceptions
- Reactive references and range functions using the Observer pattern
- Visitor-based function inspection and search
- Horizontal, vertical, and singular cell ranges
- Copy, cut, paste, and clipboard orientation preservation
- Compressed persistence with a deserialization allowlist and resource limits
- UTF-8 workbook import
- Dependency-free demonstration CLI
- JUnit 5 tests, JaCoCo coverage reports, and SpotBugs verification

## Architecture

```mermaid
flowchart LR
    API["Public API / Demo CLI"] --> CALC["Calculator<br/>workbook lifecycle"]
    CALC --> SHEET["Spreadsheet<br/>domain facade"]
    SHEET --> PARSER["Parser<br/>text → Content"]
    SHEET --> CELLS["CellCollection<br/>one-based storage"]
    SHEET --> CLIP["Clipboard<br/>copy / cut / paste"]

    CELLS --> CELL["Cell<br/>content + observers"]
    CELL --> CONTENT["Content"]
    CONTENT --> LITERAL["Literal<br/>integer / string / error"]
    CONTENT --> REF["Reference<br/>target cell"]
    CONTENT --> BINARY["BinaryFunction<br/>ADD / SUB / MUL / DIV"]
    CONTENT --> INTERVAL["IntervalFunction<br/>AVERAGE / PRODUCT / CONCAT / COALESCE"]
    INTERVAL --> RANGE["CellRange<br/>horizontal / vertical / singular"]
    RANGE --> CELL
    REF --> CELL
    CELL -. "change notification" .-> INTERVAL

    CALC --> PERSIST["Compressed persistence<br/>allowlisted deserialization"]
```

The public API is centered on `Calculator` and `Spreadsheet`. Parsing produces
polymorphic `Content` objects, cells own mutation notifications, and range
functions cache their result until an observed dependency changes. Persistence
is kept outside formula evaluation and applies a restricted object-input filter
when loading workbooks.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the domain model, parsing
grammar, evaluation sequences, observer lifecycle, clipboard rules,
persistence boundaries, invariants, and extension points.

## Tech Stack

- Java 17
- Maven
- JUnit 5
- JaCoCo
- SpotBugs
- GitHub Actions

## Repository Structure

```text
.
|-- src/main/java/xxl/
|   |-- cli/                # Standalone demonstration
|   `-- core/               # Spreadsheet domain engine
|-- src/test/java/xxl/core/ # Automated tests
|-- legacy-ui/              # Original po-uilib-based interface, not built
|-- docs/                   # Architecture documentation
|-- .github/workflows/      # CI
`-- pom.xml
```

The code under `legacy-ui/` is retained for historical context. It depends on
the course-provided `po-uilib` library and is intentionally excluded from the
standalone Maven build.

## Getting Started

Prerequisites: JDK 17+ and Maven 3.8+.

```bash
git clone https://github.com/jorgeflmendes/xxl-spreadsheet.git
cd xxl-spreadsheet
mvn clean verify
```

Run the demonstration:

```bash
java -cp target/classes xxl.cli.SpreadsheetDemo
```

Expected output:

```text
XXL Spreadsheet
----------------
1;1|12
1;2|8
1;3|20=ADD(1;1, 1;2)
2;1|13=AVERAGE(1;1:1;3)
```

## Formula Examples

```text
42
'hello
=1;1
=ADD(1;1,1;2)
=AVERAGE(1;1:1;5)
=CONCAT(2;1:2;3)
```

Coordinates are one-based and use `row;column`. Ranges are singular,
horizontal, or vertical.

## Running Tests

Run the complete quality pipeline:

```bash
mvn clean verify
```

This executes:

- 17 JUnit tests covering parsing, formulas, reactive invalidation, ranges,
  clipboard behavior, imports, users, and persistence
- Java compiler lint checks
- JaCoCo coverage report generation
- SpotBugs static analysis with high-confidence findings failing the build

The coverage report is generated at `target/site/jacoco/index.html`.

## Security

Workbook persistence uses Java serialization for compatibility with the
original project. Loading applies an object-input allowlist plus depth,
reference-count, and byte limits. Even with these controls, only load workbook
files from trusted sources.

Security concerns can be reported through [SECURITY.md](SECURITY.md).

## Limitations

- Only singular, horizontal, and vertical ranges are supported.
- Formula syntax is intentionally small and does not support nested functions.
- Persistence remains tied to Java serialization compatibility.
- The original interactive UI requires a course-specific dependency and is not
  part of the public build.
- This is an educational engine, not a replacement for a production spreadsheet.

## Roadmap

- Replace Java serialization with a versioned portable format
- Support nested expressions and a token-based parser
- Add rectangular ranges and cycle detection
- Add property-based tests for formula and clipboard invariants
- Build a small standalone terminal or web interface

## Usage Note

No standalone open-source license is currently granted. The repository is
public for portfolio review and educational inspection. Course-provided
interfaces and support material remain subject to their original terms.
