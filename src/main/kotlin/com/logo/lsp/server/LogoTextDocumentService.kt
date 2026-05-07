package com.logo.lsp.server

import com.logo.lsp.analysis.DocumentAnalysis
import com.logo.lsp.features.*
import org.eclipse.lsp4j.*
import org.eclipse.lsp4j.jsonrpc.messages.Either
import org.eclipse.lsp4j.services.LanguageClient
import org.eclipse.lsp4j.services.TextDocumentService
import java.util.concurrent.CompletableFuture

class LogoTextDocumentService : TextDocumentService {
    private var client: LanguageClient? = null
    private val documents = mutableMapOf<String, String>()
    private val analyses = mutableMapOf<String, DocumentAnalysis>()

    fun setClient(c: LanguageClient) { client = c }

    private fun analyze(uri: String): DocumentAnalysis {
        val src = documents[uri] ?: ""
        val analysis = DocumentAnalysis(src)
        analyses[uri] = analysis
        publishDiagnostics(uri, analysis)
        return analysis
    }

    private fun publishDiagnostics(uri: String, analysis: DocumentAnalysis) {
        val diags = DiagnosticsProvider.provide(analysis)
        client?.publishDiagnostics(PublishDiagnosticsParams(uri, diags))
    }

    override fun didOpen(params: DidOpenTextDocumentParams) {
        documents[params.textDocument.uri] = params.textDocument.text
        analyze(params.textDocument.uri)
    }

    override fun didChange(params: DidChangeTextDocumentParams) {
        val content = params.contentChanges.lastOrNull()?.text ?: return
        documents[params.textDocument.uri] = content
        analyze(params.textDocument.uri)
    }

    override fun didClose(params: DidCloseTextDocumentParams) {
        documents.remove(params.textDocument.uri)
        analyses.remove(params.textDocument.uri)
        client?.publishDiagnostics(PublishDiagnosticsParams(params.textDocument.uri, emptyList()))
    }

    override fun didSave(params: DidSaveTextDocumentParams) {
        params.text?.let {
            documents[params.textDocument.uri] = it
            analyze(params.textDocument.uri)
        }
    }

    override fun semanticTokensFull(params: SemanticTokensParams): CompletableFuture<SemanticTokens> {
        val analysis = analyses[params.textDocument.uri] ?: analyze(params.textDocument.uri)
        return CompletableFuture.completedFuture(SemanticTokensProvider.provide(analysis))
    }

    override fun definition(params: DefinitionParams): CompletableFuture<Either<List<Location>, List<LocationLink>>> {
        val analysis = analyses[params.textDocument.uri] ?: analyze(params.textDocument.uri)
        val location = DefinitionProvider.provide(
            analysis,
            params.textDocument.uri,
            params.position.line,
            params.position.character
        )
        val result: Either<List<Location>, List<LocationLink>> =
            Either.forLeft(listOfNotNull(location))
        return CompletableFuture.completedFuture(result)
    }

    override fun completion(params: CompletionParams): CompletableFuture<Either<List<CompletionItem>, CompletionList>> {
        val analysis = analyses[params.textDocument.uri] ?: analyze(params.textDocument.uri)
        val items = CompletionProvider.provide(analysis, params.position.line, params.position.character)
        return CompletableFuture.completedFuture(Either.forLeft(items))
    }

    override fun hover(params: HoverParams): CompletableFuture<Hover> {
        val analysis = analyses[params.textDocument.uri] ?: analyze(params.textDocument.uri)
        val hover = HoverProvider.provide(analysis, params.position.line, params.position.character)
        return CompletableFuture.completedFuture(hover)
    }
}
