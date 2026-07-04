# Security Policy

## Reporting

Please report suspected vulnerabilities privately through the repository
owner's GitHub profile contact details. Do not include sensitive exploit data
in a public issue.

## Persistence warning

XXL Spreadsheet retains Java serialization for compatibility with the original
project. The loader applies a class allowlist and resource limits, but workbook
files should still be treated as untrusted input. Only load files from sources
you trust.

## Supported version

Security fixes are applied to the latest revision of the `main` branch.
