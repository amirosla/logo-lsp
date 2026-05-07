package com.logo.lsp.features

import com.logo.lsp.analysis.DocumentAnalysis
import org.eclipse.lsp4j.*
import org.eclipse.lsp4j.jsonrpc.messages.Either

object CompletionProvider {
    fun provide(analysis: DocumentAnalysis, line: Int, col: Int): List<CompletionItem> {
        val items = mutableListOf<CompletionItem>()

        // Built-in commands
        for ((name, info) in Builtins.COMMANDS) {
            val item = CompletionItem(name)
            item.kind = if (Builtins.isKeyword(name)) CompletionItemKind.Keyword else CompletionItemKind.Function
            item.detail = info.signature
            item.documentation = Either.forLeft(info.description + if (info.example.isNotEmpty()) "\n\nExample: ${info.example}" else "")
            item.insertText = buildInsertText(name, info)
            item.insertTextFormat = InsertTextFormat.Snippet
            items.add(item)
        }

        // Keywords without entries in COMMANDS
        for (kw in listOf("TO", "END")) {
            val item = CompletionItem(kw)
            item.kind = CompletionItemKind.Keyword
            items.add(item)
        }

        // User-defined procedures
        for ((name, sym) in analysis.procedures) {
            val item = CompletionItem(name)
            item.kind = CompletionItemKind.Function
            val paramStr = sym.params.joinToString(" ") { ":$it" }
            item.detail = "$name $paramStr"
            item.documentation = Either.forLeft("User-defined procedure\nParameters: ${sym.params.joinToString(", ") { ":$it" }}")
            item.insertText = buildUserProcInsert(name, sym.params)
            item.insertTextFormat = InsertTextFormat.Snippet
            items.add(item)
        }

        // Variables
        for ((name, _) in analysis.variables) {
            val item = CompletionItem(":$name")
            item.kind = CompletionItemKind.Variable
            item.insertText = ":$name"
            items.add(item)
        }

        return items
    }

    private fun buildInsertText(name: String, info: BuiltinInfo): String {
        if (info.arity == 0) return name
        val params = parseParamNames(info.signature, info.arity)
        return if (params.isEmpty()) name
        else "$name " + params.mapIndexed { i, p -> "\${${i + 1}:$p}" }.joinToString(" ")
    }

    private fun buildUserProcInsert(name: String, params: List<String>): String {
        if (params.isEmpty()) return name
        return "$name " + params.mapIndexed { i, p -> "\${${i + 1}:$p}" }.joinToString(" ")
    }

    private fun parseParamNames(signature: String, arity: Int): List<String> {
        val parts = signature.split(" ").drop(1) // remove command name
        return if (parts.size >= arity && arity > 0) parts.take(arity) else parts
    }
}
