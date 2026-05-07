package com.logo.lsp.server

import com.logo.lsp.features.SemanticTokensProvider
import org.eclipse.lsp4j.*
import org.eclipse.lsp4j.jsonrpc.messages.Either
import org.eclipse.lsp4j.services.LanguageClient
import org.eclipse.lsp4j.services.LanguageClientAware
import org.eclipse.lsp4j.services.LanguageServer
import org.eclipse.lsp4j.services.TextDocumentService
import org.eclipse.lsp4j.services.WorkspaceService
import java.util.concurrent.CompletableFuture

class LogoLanguageServer : LanguageServer, LanguageClientAware {
    private val textDocumentService = LogoTextDocumentService()
    private val workspaceService = LogoWorkspaceService()
    private var client: LanguageClient? = null

    override fun connect(client: LanguageClient) {
        this.client = client
        textDocumentService.setClient(client)
    }

    override fun initialize(params: InitializeParams): CompletableFuture<InitializeResult> {
        val capabilities = ServerCapabilities().apply {
            textDocumentSync = Either.forLeft(TextDocumentSyncKind.Full)

            completionProvider = CompletionOptions(false, listOf(":", "\""))

            hoverProvider = Either.forLeft(true)

            definitionProvider = Either.forLeft(true)

            semanticTokensProvider = SemanticTokensWithRegistrationOptions().apply {
                legend = SemanticTokensProvider.LEGEND
                setFull(true)
                setRange(false)
            }
        }
        val serverInfo = ServerInfo("LOGO Language Server", "1.0.0")
        return CompletableFuture.completedFuture(InitializeResult(capabilities, serverInfo))
    }

    override fun initialized(params: InitializedParams) {}

    override fun shutdown(): CompletableFuture<Any> =
        CompletableFuture.completedFuture(null)

    override fun exit() {}

    override fun getTextDocumentService(): TextDocumentService = textDocumentService
    override fun getWorkspaceService(): WorkspaceService = workspaceService
}
