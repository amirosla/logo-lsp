package com.logo.lsp.parser

enum class TokenType {
    NUMBER,
    QUOTED_WORD,
    VARIABLE,
    WORD,
    LBRACKET, RBRACKET,
    LPAREN, RPAREN,
    PLUS, MINUS, STAR, SLASH,
    EQUALS, LESS, GREATER, LESS_EQ, GREATER_EQ, NOT_EQ,
    NEWLINE,
    EOF,
    UNKNOWN
}

data class Pos(val line: Int, val col: Int)

data class Token(
    val type: TokenType,
    val value: String,
    val start: Pos,
    val end: Pos
)
