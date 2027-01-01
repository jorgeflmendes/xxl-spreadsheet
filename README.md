<h1 align="center">XXL Spreadsheet</h1>

<p align="center">
  <strong>Dependency-free Java 17 spreadsheet engine with reactive formulas and compressed persistence.</strong>
</p>

<p align="center">
  Parses literals, cell references, binary and range functions, propagates updates via Observer invalidation, and runs JUnit 5, JaCoCo, and SpotBugs in CI.
</p>

<p align="center">
  <a href="https://github.com/jorgeflmendes/xxl-spreadsheet/actions/workflows/ci.yml"><img src="https://github.com/jorgeflmendes/xxl-spreadsheet/actions/workflows/ci.yml/badge.svg" alt="CI status"></a>
  <img src="https://img.shields.io/badge/Java-17-20201D" alt="Java 17">
  <img src="https://img.shields.io/badge/Build-Maven-C71A36" alt="Maven">
  <img src="https://img.shields.io/badge/Analysis-SpotBugs%20%2B%20JaCoCo-20201D" alt="SpotBugs and JaCoCo">
</p>

<p align="center">
  <a href="#overview">Overview</a> Â·
  <a href="#architecture">Architecture</a> Â·
  <a href="#getting-started">Getting started</a> Â·
  <a href="#running-tests">Tests</a> Â·
  <a href="#security">Security</a>
</p>

## Overview

XXL Spreadsheet implements an object-oriented spreadsheet engine with zero external runtime dependencies. Cells hold integer literals, string literals, cell references, or polymorphic functions. Range functions observe their argument cells and invalidate cached results automatically when any dependency changes.

| Family | Supported functions |
| --- | --- |
| Binary arithmetic | `ADD`, `SUB`, `MUL`, `DIV` |
| Integer range | `AVERAGE`, `PRODUCT` |
| String range | `CONCAT`, `COALESCE` |

The engine also supports one-dimensional ranges, Visitor-based value and function search, copy/cut/paste clipboard operations, multiple users, UTF-8 text import, and compressed workbook persistence.

## Architecture

```mermaid
flowchart LR
    API["Public API / Demo CLI"] --> CALC["Calculator<br/>workbook lifecycle"]
    CALC --> SHEET["Spreadsheet<br/>domain facade"]
    SHEET --> PARSER["Parser<br/>text â†’ Content"]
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

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the domain model, grammar, observer lifecycle, clipboard rules, and persistence boundaries.

## Repository structure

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

`legacy-ui/` is kept for historical context and excluded from the standalone Maven build because it depends on the course-provided `po-uilib` library.

## Getting started

Prerequisites: JDK 17+ and Maven 3.8+.

```bash
git clone https://github.com/jorgeflmendes/xxl-spreadsheet.git
cd xxl-spreadsheet
mvn clean verify
java -cp target/classes xxl.cli.SpreadsheetDemo
```

Formula examples (one-based `row;column` coordinates):

```text
42
'hello
=1;1
=ADD(1;1,1;2)
=AVERAGE(1;1:1;5)
=CONCAT(2;1:2;3)
```

## Running tests

```bash
mvn clean verify
```

Runs 17 JUnit 5 tests, compiler lint checks, JaCoCo coverage (`target/site/jacoco/index.html`), and SpotBugs static analysis.

## Security

Workbook persistence uses Java serialization for compatibility with the original project and enforces an `ObjectInputFilter` allowlist along with depth, reference-count, and byte limits. Only load workbook files from trusted sources. See [SECURITY.md](SECURITY.md) for vulnerability reporting.

## Limitations

- Supports singular, horizontal, and vertical ranges (not rectangular ranges) and non-nested formulas.
- Persistence remains tied to Java serialization compatibility.
- The original interactive UI requires a course-specific library and is excluded from the public build.

## Project origins

Originated in the **Object-Oriented Programming** course at Instituto Superior TÃ©cnico, University of Lisbon, then reorganized as a standalone Maven project with automated tests and static analysis.

## Usage note

No standalone open-source license is currently included. Course-provided interfaces and support material remain subject to their original terms.
