package com.logo.lsp.features

import com.logo.lsp.analysis.DocumentAnalysis
import com.logo.lsp.parser.*
import org.eclipse.lsp4j.SemanticTokens
import org.eclipse.lsp4j.SemanticTokensLegend

object SemanticTokensProvider {
    val TOKEN_TYPES = listOf("keyword", "function", "macro", "variable", "string", "number", "comment", "operator", "parameter")
    val TOKEN_MODIFIERS = listOf("definition", "declaration")

    val LEGEND = SemanticTokensLegend(TOKEN_TYPES, TOKEN_MODIFIERS)

    private const val KEYWORD   = 0
    private const val FUNCTION  = 1
    private const val MACRO     = 2
    private const val VARIABLE  = 3
    private const val STRING    = 4
    private const val NUMBER    = 5
    private const val COMMENT   = 6
    private const val OPERATOR  = 7
    private const val PARAMETER = 8

    private const val MOD_DEFINITION  = 1  // bit 0
    private const val MOD_DECLARATION = 2  // bit 1

    fun provide(analysis: DocumentAnalysis): SemanticTokens {
        val data = mutableListOf<Int>()
        val tokens = analysis.allTokens
            .filter { it.type != TokenType.EOF }
            .sortedWith(compareBy({ it.start.line }, { it.start.col }))

        var prevLine = 0
        var prevStart = 0

        for (tok in tokens) {
            val (tokenType, modifiers) = classifyToken(tok, analysis) ?: continue
            val line = tok.start.line
            val start = tok.start.col
            val length = tok.value.length + when (tok.type) {
                TokenType.QUOTED_WORD -> 1 // account for the leading "
                TokenType.VARIABLE   -> 1 // account for the leading :
                else -> 0
            }
            val deltaLine = line - prevLine
            val deltaStart = if (deltaLine == 0) start - prevStart else start
            data.add(deltaLine)
            data.add(deltaStart)
            data.add(length)
            data.add(tokenType)
            data.add(modifiers)
            prevLine = line
            prevStart = start
        }
        return SemanticTokens(data)
    }

    private fun classifyToken(tok: Token, analysis: DocumentAnalysis): Pair<Int, Int>? {
        return when (tok.type) {
            TokenType.NUMBER -> Pair(NUMBER, 0)
            TokenType.QUOTED_WORD -> Pair(STRING, 0)
            TokenType.VARIABLE -> {
                val isParam = analysis.procedures.values.any { proc ->
                    proc.params.any { it.equals(tok.value, ignoreCase = true) }
                }
                Pair(if (isParam) PARAMETER else VARIABLE, 0)
            }
            TokenType.PLUS, TokenType.MINUS, TokenType.STAR, TokenType.SLASH,
            TokenType.EQUALS, TokenType.LESS, TokenType.GREATER,
            TokenType.LESS_EQ, TokenType.GREATER_EQ, TokenType.NOT_EQ -> Pair(OPERATOR, 0)
            TokenType.WORD -> classifyWord(tok, analysis)
            else -> null
        }
    }

    private fun classifyWord(tok: Token, analysis: DocumentAnalysis): Pair<Int, Int>? {
        val name = tok.value
        return when {
            Builtins.isKeyword(name) -> Pair(KEYWORD, 0)
            name == "TRUE" || name == "FALSE" -> Pair(KEYWORD, 0)
            Builtins.isBuiltin(name) -> Pair(MACRO, 0)
            analysis.procedures.containsKey(name) -> {
                val isDef = analysis.procedures[name]?.nameRange == tok.range()
                Pair(FUNCTION, if (isDef) MOD_DEFINITION else 0)
            }
            else -> null
        }
    }
}
