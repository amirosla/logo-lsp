package com.logo.lsp.analysis

import com.logo.lsp.parser.*

data class ProcedureSymbol(
    val name: String,
    val params: List<String>,
    val defRange: Range,
    val nameRange: Range
)

data class VariableSymbol(
    val name: String,
    val defRange: Range,
    val nameRange: Range
)

data class Reference(
    val name: String,
    val range: Range,
    val kind: RefKind
)

enum class RefKind { PROCEDURE, VARIABLE }

class DocumentAnalysis(val source: String) {
    val program: Program
    val parseErrors: List<ParseError>
    val procedures = mutableMapOf<String, ProcedureSymbol>()
    val variables = mutableMapOf<String, VariableSymbol>()
    val procedureRefs = mutableListOf<Reference>()
    val variableRefs = mutableListOf<Reference>()
    val allTokens: List<Token>

    init {
        val lexer = Lexer(source)
        allTokens = lexer.tokenize()
        val parser = Parser(allTokens)
        program = parser.parse()
        parseErrors = parser.errors
        collectSymbols(program.stmts, isTopLevel = true)
    }

    private fun collectSymbols(stmts: List<Stmt>, isTopLevel: Boolean, localVars: MutableSet<String> = mutableSetOf()) {
        for (stmt in stmts) {
            when (stmt) {
                is ProcDef -> {
                    procedures[stmt.name] = ProcedureSymbol(
                        stmt.name,
                        stmt.params.map { it.value },
                        stmt.range,
                        stmt.nameToken.range()
                    )
                    val procLocals = stmt.params.map { it.value }.toMutableSet()
                    collectSymbols(stmt.body, isTopLevel = false, localVars = procLocals)
                }
                is MakeStmt -> {
                    val vname = stmt.varName.lowercase()
                    if (!variables.containsKey(vname)) {
                        variables[vname] = VariableSymbol(vname, stmt.range, stmt.varToken.range())
                    }
                    localVars.add(vname)
                    collectExprs(listOf(stmt.value), localVars)
                }
                is LocalStmt -> {
                    val vname = stmt.varToken.value.lowercase()
                    localVars.add(vname)
                    if (!variables.containsKey(vname)) {
                        variables[vname] = VariableSymbol(vname, stmt.range, stmt.varToken.range())
                    }
                }
                is CommandStmt -> {
                    procedureRefs.add(Reference(stmt.name, stmt.nameToken.range(), RefKind.PROCEDURE))
                    collectExprs(stmt.args, localVars)
                }
                is IfStmt -> {
                    collectExprs(listOf(stmt.condition), localVars)
                    collectSymbols(stmt.thenBody, isTopLevel, localVars)
                    stmt.elseBody?.let { collectSymbols(it, isTopLevel, localVars) }
                }
                is RepeatStmt -> {
                    collectExprs(listOf(stmt.count), localVars)
                    collectSymbols(stmt.body, isTopLevel, localVars)
                }
                is WhileStmt -> {
                    collectSymbols(stmt.condition, isTopLevel, localVars)
                    collectSymbols(stmt.body, isTopLevel, localVars)
                }
                is ForStmt -> {
                    val vname = stmt.varToken.value.lowercase()
                    localVars.add(vname)
                    collectExprs(listOfNotNull(stmt.start, stmt.limit, stmt.step), localVars)
                    collectSymbols(stmt.body, isTopLevel, localVars)
                }
                is OutputStmt -> collectExprs(listOf(stmt.value), localVars)
                is StopStmt -> {}
                is RunStmt -> collectExprs(listOf(stmt.block), localVars)
            }
        }
    }

    private fun collectExprs(exprs: List<Expr>, localVars: MutableSet<String>) {
        for (expr in exprs) {
            when (expr) {
                is VarRef -> variableRefs.add(Reference(expr.name.lowercase(), expr.range, RefKind.VARIABLE))
                is FuncCall -> {
                    procedureRefs.add(Reference(expr.name, expr.nameToken.range(), RefKind.PROCEDURE))
                    collectExprs(expr.args, localVars)
                }
                is BinOp -> collectExprs(listOf(expr.left, expr.right), localVars)
                is UnaryMinus -> collectExprs(listOf(expr.operand), localVars)
                is ListLit -> collectExprs(expr.items, localVars)
                is BlockExpr -> collectSymbols(expr.stmts, isTopLevel = false, localVars = localVars.toMutableSet())
                else -> {}
            }
        }
    }
}
