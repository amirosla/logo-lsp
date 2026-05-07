package com.logo.lsp.parser

data class ParseError(val message: String, val range: Range)

class Parser(tokens: List<Token>) {
    private val tokens = tokens.filter { it.type != TokenType.NEWLINE || it.type == TokenType.EOF }
    private val allTokens = tokens
    private var pos = 0
    val errors = mutableListOf<ParseError>()

    private fun peek() = allTokens.getOrElse(pos) { allTokens.last() }
    private fun peekNonNl(): Token {
        var i = pos
        while (i < allTokens.size && allTokens[i].type == TokenType.NEWLINE) i++
        return allTokens.getOrElse(i) { allTokens.last() }
    }
    private fun advance(): Token {
        val t = allTokens[pos]
        pos++
        return t
    }
    private fun skipNewlines() { while (peek().type == TokenType.NEWLINE) advance() }
    private fun at(type: TokenType) = peek().type == type
    private fun atNonNl(type: TokenType) = peekNonNl().type == type

    private fun expect(type: TokenType, context: String = ""): Token? {
        skipNewlines()
        return if (at(type)) advance()
        else {
            errors.add(ParseError("Expected $type${if (context.isNotEmpty()) " in $context" else ""}, got '${peek().value}'", peek().range()))
            null
        }
    }

    fun parse(): Program {
        val stmts = mutableListOf<Stmt>()
        val start = peek().start
        skipNewlines()
        while (!at(TokenType.EOF)) {
            parseStmt()?.let { stmts.add(it) }
            skipNewlines()
        }
        return Program(stmts, Range(start.line, start.col, peek().end.line, peek().end.col))
    }

    private fun parseStmt(): Stmt? {
        skipNewlines()
        val t = peek()
        return when {
            t.type == TokenType.EOF -> null
            t.type == TokenType.WORD && t.value == "TO" -> parseProcDef()
            t.type == TokenType.WORD && t.value == "END" -> null
            t.type == TokenType.WORD && t.value == "MAKE" -> parseMake()
            t.type == TokenType.WORD && t.value == "LOCAL" -> parseLocal()
            t.type == TokenType.WORD && t.value in setOf("IF", "IFELSE") -> parseIf()
            t.type == TokenType.WORD && t.value == "REPEAT" -> parseRepeat()
            t.type == TokenType.WORD && t.value == "WHILE" -> parseWhile()
            t.type == TokenType.WORD && t.value == "FOR" -> parseFor()
            t.type == TokenType.WORD && t.value in setOf("OUTPUT", "OP") -> parseOutput()
            t.type == TokenType.WORD && t.value == "STOP" -> { advance(); StopStmt(t.range()) }
            t.type == TokenType.WORD && t.value == "RUN" -> parseRun()
            t.type == TokenType.WORD -> parseCommand()
            t.type == TokenType.LBRACKET -> { advance(); null } // stray bracket
            else -> { advance(); null }
        }
    }

    private fun parseProcDef(): ProcDef {
        val start = peek()
        advance() // TO
        skipNewlines()
        val nameToken = if (at(TokenType.WORD)) advance()
        else {
            errors.add(ParseError("Expected procedure name after TO", peek().range()))
            return ProcDef(Token(TokenType.WORD, "?", start.start, start.end), emptyList(), emptyList(), start.range())
        }
        val params = mutableListOf<Token>()
        while (at(TokenType.VARIABLE)) params.add(advance())
        skipNewlines()
        val body = mutableListOf<Stmt>()
        while (!at(TokenType.EOF) && !(at(TokenType.WORD) && peek().value == "END")) {
            parseStmt()?.let { body.add(it) }
            skipNewlines()
        }
        val end = peek()
        if (at(TokenType.WORD) && peek().value == "END") advance()
        else errors.add(ParseError("Missing END for procedure ${nameToken.value}", end.range()))
        return ProcDef(nameToken, params, body, Range(start.start.line, start.start.col, end.end.line, end.end.col))
    }

    private fun parseMake(): MakeStmt {
        val start = advance() // MAKE
        skipNewlines()
        val varToken = when {
            at(TokenType.QUOTED_WORD) -> {
                val t = advance()
                Token(TokenType.VARIABLE, t.value, t.start, t.end)
            }
            at(TokenType.VARIABLE) -> advance()
            else -> {
                errors.add(ParseError("Expected variable name after MAKE", peek().range()))
                Token(TokenType.VARIABLE, "?", peek().start, peek().end)
            }
        }
        val value = parseExpr() ?: NumberLit(0.0, peek().range())
        return MakeStmt(varToken, value, Range(start.start.line, start.start.col, value.range.endLine, value.range.endCol))
    }

    private fun parseLocal(): LocalStmt {
        val start = advance() // LOCAL
        skipNewlines()
        val varToken = when {
            at(TokenType.QUOTED_WORD) -> {
                val t = advance()
                Token(TokenType.VARIABLE, t.value, t.start, t.end)
            }
            at(TokenType.VARIABLE) -> advance()
            else -> {
                errors.add(ParseError("Expected variable name after LOCAL", peek().range()))
                Token(TokenType.VARIABLE, "?", peek().start, peek().end)
            }
        }
        return LocalStmt(varToken, Range(start.start.line, start.start.col, varToken.end.line, varToken.end.col))
    }

    private fun parseIf(): IfStmt {
        val start = advance() // IF or IFELSE
        val isElse = start.value == "IFELSE"
        val cond = parseExpr() ?: NumberLit(0.0, peek().range())
        val thenBody = parseBlock()
        val elseBody = if (isElse) parseBlock() else null
        val endPos = peek()
        return IfStmt(cond, thenBody, elseBody, Range(start.start.line, start.start.col, endPos.end.line, endPos.end.col))
    }

    private fun parseRepeat(): RepeatStmt {
        val start = advance() // REPEAT
        val count = parseExpr() ?: NumberLit(0.0, peek().range())
        val body = parseBlock()
        val endPos = peek()
        return RepeatStmt(count, body, Range(start.start.line, start.start.col, endPos.end.line, endPos.end.col))
    }

    private fun parseWhile(): WhileStmt {
        val start = advance() // WHILE
        val cond = parseBlockRaw()
        val body = parseBlock()
        val endPos = peek()
        return WhileStmt(cond, body, Range(start.start.line, start.start.col, endPos.end.line, endPos.end.col))
    }

    private fun parseFor(): ForStmt {
        val start = advance() // FOR
        skipNewlines()
        expect(TokenType.LBRACKET, "FOR")
        skipNewlines()
        val varToken = if (at(TokenType.WORD)) advance()
            else Token(TokenType.WORD, "?", peek().start, peek().end)
        val startExpr = parseExpr() ?: NumberLit(0.0, peek().range())
        val limitExpr = parseExpr() ?: NumberLit(0.0, peek().range())
        val stepExpr = if (!at(TokenType.RBRACKET)) parseExpr() else null
        skipNewlines()
        expect(TokenType.RBRACKET, "FOR")
        val body = parseBlock()
        val endPos = peek()
        return ForStmt(varToken, startExpr, limitExpr, stepExpr, body,
            Range(start.start.line, start.start.col, endPos.end.line, endPos.end.col))
    }

    private fun parseOutput(): OutputStmt {
        val start = advance() // OUTPUT / OP
        val value = parseExpr() ?: NumberLit(0.0, peek().range())
        return OutputStmt(value, Range(start.start.line, start.start.col, value.range.endLine, value.range.endCol))
    }

    private fun parseRun(): RunStmt {
        val start = advance() // RUN
        val block = parseExpr() ?: ListLit(emptyList(), peek().range())
        return RunStmt(block, Range(start.start.line, start.start.col, block.range.endLine, block.range.endCol))
    }

    private fun parseCommand(): CommandStmt {
        val nameToken = advance()
        val arity = Builtins.arity(nameToken.value) ?: 0
        val args = mutableListOf<Expr>()
        if (arity < 0) {
            // variadic — collect until end of line or rbracket
            while (!at(TokenType.NEWLINE) && !at(TokenType.EOF) && !at(TokenType.RBRACKET)) {
                parseExpr()?.let { args.add(it) } ?: break
            }
        } else {
            repeat(arity) {
                if (!at(TokenType.NEWLINE) && !at(TokenType.EOF) && !at(TokenType.RBRACKET))
                    parseExpr()?.let { args.add(it) }
            }
        }
        val endPos = if (args.isNotEmpty()) args.last().range else nameToken.range()
        return CommandStmt(nameToken, args, Range(nameToken.start.line, nameToken.start.col, endPos.endLine, endPos.endCol))
    }

    private fun parseBlock(): List<Stmt> {
        skipNewlines()
        if (!at(TokenType.LBRACKET)) {
            errors.add(ParseError("Expected '[' to start block", peek().range()))
            return emptyList()
        }
        return parseBlockRaw()
    }

    private fun parseBlockRaw(): List<Stmt> {
        skipNewlines()
        if (!at(TokenType.LBRACKET)) return emptyList()
        advance() // [
        skipNewlines()
        val stmts = mutableListOf<Stmt>()
        while (!at(TokenType.RBRACKET) && !at(TokenType.EOF)) {
            parseStmt()?.let { stmts.add(it) }
            skipNewlines()
        }
        if (at(TokenType.RBRACKET)) advance() else errors.add(ParseError("Missing ']'", peek().range()))
        return stmts
    }

    // Expression parsing with operator precedence
    private fun parseExpr(): Expr? = parseInfix(0)

    private fun parseInfix(minPrec: Int): Expr? {
        var left = parseUnary() ?: return null
        while (true) {
            val op = peek()
            val prec = opPrec(op.type) ?: break
            if (prec < minPrec) break
            advance()
            val right = parseInfix(prec + 1) ?: break
            left = BinOp(op, left, right, Range(left.range.startLine, left.range.startCol, right.range.endLine, right.range.endCol))
        }
        return left
    }

    private fun opPrec(t: TokenType) = when (t) {
        TokenType.EQUALS, TokenType.NOT_EQ, TokenType.LESS, TokenType.GREATER,
        TokenType.LESS_EQ, TokenType.GREATER_EQ -> 1
        TokenType.PLUS, TokenType.MINUS -> 2
        TokenType.STAR, TokenType.SLASH -> 3
        else -> null
    }

    private fun parseUnary(): Expr? {
        if (at(TokenType.MINUS)) {
            val op = advance()
            val operand = parsePrimary() ?: return null
            return UnaryMinus(operand, Range(op.start.line, op.start.col, operand.range.endLine, operand.range.endCol))
        }
        return parsePrimary()
    }

    private fun parsePrimary(): Expr? {
        skipNewlines()
        val t = peek()
        return when (t.type) {
            TokenType.NUMBER -> { advance(); NumberLit(t.value.toDoubleOrNull() ?: 0.0, t.range()) }
            TokenType.QUOTED_WORD -> { advance(); WordLit(t.value, t.range()) }
            TokenType.VARIABLE -> { advance(); VarRef(t, t.range()) }
            TokenType.LBRACKET -> {
                advance() // [
                val items = mutableListOf<Expr>()
                val stmts = mutableListOf<Stmt>()
                val startR = t.range()
                while (!at(TokenType.RBRACKET) && !at(TokenType.EOF)) {
                    skipNewlines()
                    if (at(TokenType.RBRACKET) || at(TokenType.EOF)) break
                    // Try to parse as expr first (for list literals), but also support stmts
                    val innerT = peek()
                    if (innerT.type == TokenType.WORD && Builtins.isCommand(innerT.value)) {
                        parseStmt()?.let { stmts.add(it) }
                    } else {
                        parseExpr()?.let { items.add(it) }
                    }
                }
                val endT = peek()
                if (at(TokenType.RBRACKET)) advance()
                val r = Range(startR.startLine, startR.startCol, endT.end.line, endT.end.col)
                if (stmts.isNotEmpty()) BlockExpr(stmts, r) else ListLit(items, r)
            }
            TokenType.LPAREN -> {
                advance()
                val inner = parseExpr()
                expect(TokenType.RPAREN)
                inner
            }
            TokenType.WORD -> {
                val arity = Builtins.arity(t.value)
                if (arity != null) {
                    // built-in function returning a value
                    advance()
                    val args = mutableListOf<Expr>()
                    if (arity < 0) {
                        // variadic
                        while (!at(TokenType.NEWLINE) && !at(TokenType.EOF) && !at(TokenType.RBRACKET) && !at(TokenType.RPAREN))
                            parseExpr()?.let { args.add(it) } ?: break
                    } else {
                        repeat(arity) {
                            if (!at(TokenType.NEWLINE) && !at(TokenType.EOF) && !at(TokenType.RBRACKET) && !at(TokenType.RPAREN))
                                parseExpr()?.let { args.add(it) }
                        }
                    }
                    val end = if (args.isNotEmpty()) args.last().range else t.range()
                    FuncCall(t, args, Range(t.start.line, t.start.col, end.endLine, end.endCol))
                } else {
                    // user-defined procedure call as expression
                    advance()
                    val args = mutableListOf<Expr>()
                    while (!at(TokenType.NEWLINE) && !at(TokenType.EOF) && !at(TokenType.RBRACKET) && !at(TokenType.RPAREN)) {
                        val next = peek()
                        if (next.type == TokenType.WORD && (Builtins.isCommand(next.value) || next.value == "END")) break
                        parseExpr()?.let { args.add(it) } ?: break
                    }
                    val end = if (args.isNotEmpty()) args.last().range else t.range()
                    FuncCall(t, args, Range(t.start.line, t.start.col, end.endLine, end.endCol))
                }
            }
            else -> null
        }
    }
}

// Forward reference to Builtins used by parser
private object Builtins {
    fun arity(name: String): Int? = com.logo.lsp.features.Builtins.COMMANDS[name]?.arity
    fun isCommand(name: String): Boolean = com.logo.lsp.features.Builtins.COMMANDS.containsKey(name)
}
