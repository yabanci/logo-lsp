# logo-lsp

A [Language Server Protocol](https://microsoft.github.io/language-server-protocol/)
implementation for the [LOGO](https://turtleacademy.com/) programming language,
written in Java 21.

![ci](https://github.com/yabanci/logo-lsp/actions/workflows/ci.yml/badge.svg)

## Status

Work in progress.

## LOGO subset

| Feature | Supported |
|---|---|
| Comments `; ...` | ✓ |
| Numbers, `"word`, `:name` | ✓ |
| `to NAME [:p ...] body end` | ✓ |
| Built-ins (fd, bk, rt, lt, repeat, if, ifelse, make, print, output, stop, ...) | ✓ |
| Lists `[ ... ]` | ✓ |
| Infix `+ - * /`, comparisons | ✓ |
| `and`, `or`, `not` | ✓ |
| File I/O, `runresult`, property lists | ✗ |

## Build and run

See README at end of project.
