package com.logo.lsp.parser

data class Range(val startLine: Int, val startCol: Int, val endLine: Int, val endCol: Int)

fun Token.range() = Range(start.line, start.col, end.line, end.col)
fun Pos.toRange() = Range(line, col, line, col)

sealed class Node { abstract val range: Range }

sealed class Stmt : Node()
sealed class Expr : Node()

data class Program(val stmts: List<Stmt>, override val range: Range) : Node()

data class ProcDef(
    val nameToken: Token,
    val params: List<Token>,
    val body: List<Stmt>,
    override val range: Range
) : Stmt() {
    val name get() = nameToken.value
}

data class CommandStmt(
    val nameToken: Token,
    val args: List<Expr>,
    override val range: Range
) : Stmt() {
    val name get() = nameToken.value
}

data class MakeStmt(
    val varToken: Token,
    val value: Expr,
    override val range: Range
) : Stmt() {
    val varName get() = varToken.value
}

data class LocalStmt(
    val varToken: Token,
    override val range: Range
) : Stmt()

data class IfStmt(
    val condition: Expr,
    val thenBody: List<Stmt>,
    val elseBody: List<Stmt>?,
    override val range: Range
) : Stmt()

data class RepeatStmt(
    val count: Expr,
    val body: List<Stmt>,
    override val range: Range
) : Stmt()

data class WhileStmt(
    val condition: List<Stmt>,
    val body: List<Stmt>,
    override val range: Range
) : Stmt()

data class ForStmt(
    val varToken: Token,
    val start: Expr,
    val limit: Expr,
    val step: Expr?,
    val body: List<Stmt>,
    override val range: Range
) : Stmt()

data class OutputStmt(val value: Expr, override val range: Range) : Stmt()
data class StopStmt(override val range: Range) : Stmt()
data class RunStmt(val block: Expr, override val range: Range) : Stmt()

// Expressions
data class NumberLit(val value: Double, override val range: Range) : Expr()
data class WordLit(val value: String, override val range: Range) : Expr()
data class ListLit(val items: List<Expr>, override val range: Range) : Expr()
data class VarRef(val nameToken: Token, override val range: Range) : Expr() {
    val name get() = nameToken.value
}
data class FuncCall(
    val nameToken: Token,
    val args: List<Expr>,
    override val range: Range
) : Expr() {
    val name get() = nameToken.value
}
data class BinOp(val op: Token, val left: Expr, val right: Expr, override val range: Range) : Expr()
data class UnaryMinus(val operand: Expr, override val range: Range) : Expr()
data class BlockExpr(val stmts: List<Stmt>, override val range: Range) : Expr()
