package com.logo.lsp.features

import com.logo.lsp.analysis.DocumentAnalysis
import com.logo.lsp.parser.TokenType
import org.eclipse.lsp4j.Hover
import org.eclipse.lsp4j.MarkupContent
import org.eclipse.lsp4j.MarkupKind
import org.eclipse.lsp4j.Position
import org.eclipse.lsp4j.Range

object HoverProvider {
    fun provide(analysis: DocumentAnalysis, line: Int, col: Int): Hover? {
        val token = analysis.allTokens.firstOrNull { tok ->
            tok.type != TokenType.EOF && tok.type != TokenType.NEWLINE &&
            tok.start.line == line && col >= tok.start.col && col <= tok.end.col
        } ?: return null

        val range = Range(
            Position(token.start.line, token.start.col),
            Position(token.end.line, token.end.col)
        )

        val content = when (token.type) {
            TokenType.WORD -> hoverForWord(token.value, analysis, range)
            TokenType.VARIABLE -> hoverForVariable(token.value, analysis, range)
            TokenType.NUMBER -> Hover(MarkupContent(MarkupKind.MARKDOWN, "**Number:** `${token.value}`"), range)
            TokenType.QUOTED_WORD -> Hover(MarkupContent(MarkupKind.MARKDOWN, "**String:** `\"${token.value}\"`"), range)
            else -> null
        }
        return content
    }

    private fun hoverForWord(name: String, analysis: DocumentAnalysis, range: Range): Hover? {
        // Built-in
        Builtins.COMMANDS[name]?.let { info ->
            val md = buildString {
                appendLine("**`${info.signature}`**")
                appendLine()
                appendLine(info.description)
                if (info.example.isNotEmpty()) {
                    appendLine()
                    appendLine("**Example:**")
                    appendLine("```logo")
                    appendLine(info.example)
                    appendLine("```")
                }
            }
            return Hover(MarkupContent(MarkupKind.MARKDOWN, md.trimEnd()), range)
        }

        // User procedure definition
        analysis.procedures[name]?.let { sym ->
            val paramStr = sym.params.joinToString(", ") { ":$it" }
            val md = buildString {
                appendLine("**Procedure** `$name`")
                if (sym.params.isNotEmpty()) {
                    appendLine()
                    appendLine("**Parameters:** $paramStr")
                }
                appendLine()
                appendLine("*Defined at line ${sym.nameRange.startLine + 1}*")
            }
            return Hover(MarkupContent(MarkupKind.MARKDOWN, md.trimEnd()), range)
        }

        return null
    }

    private fun hoverForVariable(name: String, analysis: DocumentAnalysis, range: Range): Hover? {
        val sym = analysis.variables[name.lowercase()]
        val md = buildString {
            appendLine("**Variable** `:$name`")
            sym?.let {
                appendLine()
                appendLine("*Defined at line ${it.nameRange.startLine + 1}*")
            }
        }
        return Hover(MarkupContent(MarkupKind.MARKDOWN, md.trimEnd()), range)
    }
}
