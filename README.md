# LOGO Language Server

An LSP server for the [LOGO programming language](https://el.media.mit.edu/logo-foundation/what_is_logo/logo_programming.html), written in Kotlin using [LSP4J](https://github.com/eclipse-lsp4j/lsp-4j).

## Features

| Feature | Description |
|---------|-------------|
| **Syntax Highlighting** | Semantic tokens for keywords, built-in commands, user procedures, variables, strings, numbers, and operators |
| **Go-to-Definition** | Jump to the definition of any user-defined procedure or variable |
| **Diagnostics** | Errors for syntax problems and undefined procedures; warnings for potentially undefined variables |
| **Completion** | Auto-complete for all built-in LOGO commands and user-defined procedures, with snippet support |
| **Hover** | Documentation for built-in commands and signatures for user-defined procedures |

## Supported LOGO Syntax

- Procedure definitions: `TO name :param1 :param2 … END`
- Variable assignment: `MAKE "varname value`
- Control flow: `IF`, `IFELSE`, `REPEAT`, `WHILE`, `FOR`
- Turtle graphics: `FORWARD`, `BACK`, `LEFT`, `RIGHT`, `PENUP`, `PENDOWN`, `SETXY`, etc.
- Math: `SUM`, `DIFFERENCE`, `PRODUCT`, `QUOTIENT`, `SQRT`, `RANDOM`, and infix operators `+ - * / = < > <= >= <>`
- Lists: `LIST`, `FIRST`, `LAST`, `BUTFIRST`, `BUTLAST`, `SENTENCE`, `ITEM`, etc.
- I/O: `PRINT`, `SHOW`, `TYPE`, `READWORD`, `READLIST`
- Comments: `; this is a comment`

## Building

Requires **Java 17+** and **Gradle** (wrapper included).

```bash
./gradlew jar
```

The fat JAR will be produced at `build/libs/logo-lsp-1.0.0.jar`.

## Running the Server

The server communicates over **stdin/stdout** using the LSP JSON-RPC protocol.

```bash
java -jar build/libs/logo-lsp-1.0.0.jar
```

## Connecting to an LSP Client

### LSP4IJ (IntelliJ IDEA / JetBrains IDEs)

1. Install the [LSP4IJ plugin](https://plugins.jetbrains.com/plugin/23257-lsp4ij) from the JetBrains Marketplace.
2. Go to **Settings → Languages & Frameworks → Language Servers → Add**.
3. Configure a new server:
   - **Name:** LOGO Language Server
   - **Command:** `java -jar /absolute/path/to/logo-lsp-1.0.0.jar`
4. Under **File type mappings**, add an extension: `*.logo` → your new server.
5. Open any `.logo` file to activate the server.

### VS Code (with `vscode-languageclient`)

Create a simple VS Code extension that starts the server:

```json
{
  "command": "java",
  "args": ["-jar", "/absolute/path/to/logo-lsp-1.0.0.jar"],
  "documentSelector": [{ "scheme": "file", "language": "logo" }]
}
```

Register `.logo` files as the `logo` language in your extension's `package.json`.

### Neovim (via `nvim-lspconfig`)

```lua
local lspconfig = require('lspconfig')
local configs = require('lspconfig.configs')

if not configs.logo_ls then
  configs.logo_ls = {
    default_config = {
      cmd = { 'java', '-jar', '/absolute/path/to/logo-lsp-1.0.0.jar' },
      filetypes = { 'logo' },
      root_dir = lspconfig.util.find_git_ancestor,
    },
  }
end

lspconfig.logo_ls.setup {}
```

## Architecture

```
src/main/kotlin/com/logo/lsp/
├── Main.kt                         Entry point — wires stdin/stdout to LSP4J launcher
├── server/
│   ├── LogoLanguageServer.kt       Implements LanguageServer, declares capabilities
│   ├── LogoTextDocumentService.kt  Handles open/change/save, dispatches to feature providers
│   └── LogoWorkspaceService.kt     Stub workspace service
├── parser/
│   ├── Token.kt                    Token types and position data
│   ├── Lexer.kt                    Hand-written lexer producing a flat token list
│   ├── Ast.kt                      Sealed AST node hierarchy (Stmt / Expr subtypes)
│   └── Parser.kt                   Recursive-descent parser producing a typed AST
├── analysis/
│   └── DocumentAnalysis.kt         Single-pass AST walk: collects procedure/variable symbols
│                                   and all references, feeds every feature provider
└── features/
    ├── Builtins.kt                 Registry of all built-in LOGO commands with arity,
    │                               signature, description, and example
    ├── SemanticTokens.kt           Maps tokens to LSP semantic token types
    ├── Definition.kt               Resolves go-to-definition from reference → symbol range
    ├── Diagnostics.kt              Produces LSP Diagnostics from parse errors and analysis
    ├── Completion.kt               Builds CompletionItem list with snippet insert text
    └── Hover.kt                    Returns Markdown hover content for commands and symbols
```

### Key Design Decisions

**Hand-written lexer and parser.** LOGO's grammar is small enough that a hand-written recursive-descent parser is simpler, faster, and easier to extend than a generated one. This also avoids pulling in a heavy ANTLR dependency.

**Single-document analysis pass.** `DocumentAnalysis` lexes, parses, and walks the AST in one shot on every document change. This keeps the server simple and state-free across files — LOGO programs are typically single-file.

**Two-phase symbol collection.** The parser needs to know procedure arities to correctly parse arguments. User-defined procedure signatures are collected in the first AST walk and forwarded to every feature provider.

**Best-effort parsing.** The parser recovers from errors by skipping unknown tokens rather than aborting, so diagnostics, highlighting, and completion continue to work even in partially-written code.

## Example LOGO file

```logo
; Draw a polygon with n sides
TO POLYGON :n :size
  REPEAT :n [
    FORWARD :size
    RIGHT 360 / :n
  ]
END

; Draw a flower
TO FLOWER :petals :size
  REPEAT :petals [
    POLYGON 6 :size
    RIGHT 360 / :petals
  ]
END

CLEARSCREEN
FLOWER 12 50
```
