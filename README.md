# logo-lsp

A [Language Server Protocol](https://microsoft.github.io/language-server-protocol/)
implementation for the [LOGO](https://turtleacademy.com/) programming language,
written in Java 21.

![ci](https://github.com/yabanci/logo-lsp/actions/workflows/ci.yml/badge.svg)

## Features

| LSP feature | Method | Notes |
|---|---|---|
| Syntax highlighting | `textDocument/semanticTokens/full` | keyword, function, parameter, variable, number, string, comment, operator |
| Go-to-declaration | `textDocument/definition` | procedures, parameters, globals |
| Diagnostics | `textDocument/publishDiagnostics` | parse errors, unknown symbol, arity mismatch |
| Hover | `textDocument/hover` | built-in docs + user procedure signatures |

## LOGO subset

| Feature | Supported |
|---|---|
| Comments `; ...` | ✓ |
| Numbers, `"word`, `:name` | ✓ |
| `to NAME [:p ...] body end` | ✓ |
| Built-ins (fd, bk, rt, lt, repeat, if, ifelse, make, print, output, stop, ...) | ✓ |
| Lists `[ ... ]` for control bodies | ✓ |
| Infix `+ - * /`, comparisons `< > = <= >=` | ✓ |
| `and`, `or`, `not` | ✓ |
| File I/O, `runresult`, full property lists | ✗ |

Keywords are case-insensitive. Procedure calls have no parens; argument count is
driven by an arity table (built-ins) or a discovery pass over user `to` blocks.
`make` creates a file-global; real LOGO is dynamically scoped, this is a
deliberate simplification.

## Build

Requires JDK 21.

```bash
./mvnw verify
```

This compiles, runs tests, and produces a self-contained shaded jar at
`target/logo-lsp-0.1.0-all.jar`. Run only the tests with `./mvnw test`.

## Run

The server speaks LSP over stdio:

```bash
./mvnw package -DskipTests
./bin/logo-lsp
# or directly:
java -jar target/logo-lsp-0.1.0-all.jar
```

## Connect to an LSP client

### IntelliJ IDEA via [LSP4IJ](https://github.com/redhat-developer/lsp4ij)

1. Install the LSP4IJ plugin.
2. **File → New → Language Server**.
3. Set:
   - **Name**: LOGO
   - **Command**: `<path-to-repo>/logo-lsp/bin/logo-lsp`
   - **Mappings → File name patterns**: `*.logo`
4. Run `./mvnw package -DskipTests` once before first use.
5. Open any `.logo` file (try `examples/square.logo`).

### Helix

In `~/.config/helix/languages.toml`:

```toml
[[language]]
name = "logo"
scope = "source.logo"
file-types = ["logo"]
language-servers = ["logo-lsp"]

[language-server.logo-lsp]
command = "/abs/path/logo-lsp/bin/logo-lsp"
```

## Architecture

```
                    stdio (LSP4J Launcher)
                            │
                            ▼
           ┌──────  LogoLanguageServer  ──────┐
           │                                  │
   LogoTextDocumentService          LogoWorkspaceService
           │
           ▼
        features/
        ├─ SemanticTokensProvider
        ├─ DefinitionProvider
        ├─ DiagnosticsProvider
        └─ HoverProvider
                    │
                    ▼
           DocumentRegistry  (uri → Document)
                    │
                    ▼
           Document = { source, AST, SymbolTable, parseErrors }
                    ▲
                    │
        parser/   ── Lexer ── ArityDiscovery ── Parser ── ast/
                    ▲
                    │
        analysis/ ── SymbolTable, Builtins, Positions
```

### Modules

- **`parser/`** — `Lexer` produces `Token`s with `(offset, length, line, column)`.
  `Parser` is a hand-rolled recursive-descent that calls `ArityDiscovery` first to
  build a `name → arity` map from every `to` block, so paren-less call sites can
  consume the right number of argument expressions. AST is a sealed hierarchy of
  records carrying `Range`. Parser never returns null; on syntax errors it emits
  a `ParseError`, recovers to a stable boundary (top-level `to`/`end`), and keeps
  going.
- **`analysis/`** — `SymbolTable` indexes procedures (built-in + user), parameters
  (per-procedure scope), and globals (created by `make`). `Positions` converts
  source offsets to LSP `Position`s using a precomputed line-start array.
  `Document` ties everything together: source + parse result + symbol table.
- **`server/`** — LSP4J glue. `DocumentRegistry` holds `uri → Document` and
  re-analyzes on every `didOpen`/`didChange`. Feature requests dispatch to pure
  static providers in `features/`.
- **`features/`** — pure functions `(Document, params) → response`. Easy to
  unit-test without spinning up the LSP transport.

### Design notes

- **Two-pass parsing.** LOGO calls have no parens, so `fd 100 rt 90` parses as
  two statements only because the parser knows `fd` has arity 1. Pass 1 walks
  tokens to discover user-procedure arities; pass 2 is the actual recursive-
  descent. Built-in arities live in `Builtins.ARITY`.
- **Unknown calls are arity 0.** If pass 1 didn't see a `to` and the name isn't
  a built-in, the call parses as a bare reference and `DiagnosticsProvider`
  reports it as `LOGO002 unknown procedure`. Better than blocking the parse.
- **Error recovery on missing `end`.** The procedure-body loop also stops on
  `TO`, so a forgotten `end` doesn't swallow the next procedure.
- **Single-file workspace.** Each `Document` is independent; there is no
  `workspace/symbol`, no file watcher, no cross-file go-to. Adequate for the
  test-task scope and keeps the server small.
- **Full text sync.** `didChange` re-parses the whole document. LOGO files are
  small enough that this is cheap and avoids the complexity of incremental sync.

## Testing

`./mvnw test` runs the JUnit 5 + AssertJ suite covering:

- `parser/` — tokenization, every grammar production, error recovery on
  malformed inputs.
- `analysis/` — symbol table indexing, scope resolution, case-insensitive
  lookup, parameter shadowing.
- `features/` — golden assertions on semantic tokens, definition resolution,
  diagnostic codes.

CI runs the same suite on every push and pull request via GitHub Actions
(`.github/workflows/ci.yml`).

## Project layout

```
logo-lsp/
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/
├── bin/logo-lsp                    launcher script
├── .github/workflows/ci.yml
├── examples/                       sample .logo programs
├── src/main/java/dev/aozhetov/logolsp/
│   ├── Main.java
│   ├── server/      LSP4J Launcher + services
│   ├── parser/      Lexer, Parser, ArityDiscovery, ast/
│   ├── analysis/    Document, SymbolTable, Positions, Builtins
│   └── features/    SemanticTokens, Definition, Diagnostics, Hover
└── src/test/java/...
```

## License

MIT.
