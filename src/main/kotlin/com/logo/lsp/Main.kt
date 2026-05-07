package com.logo.lsp

import com.logo.lsp.server.LogoLanguageServer
import org.eclipse.lsp4j.launch.LSPLauncher
import java.io.InputStream
import java.io.OutputStream
import java.io.PrintStream

fun main() {
    // Redirect stdout to stderr so LSP JSON-RPC can use stdout exclusively
    val stdout: OutputStream = System.out
    System.setOut(PrintStream(System.err))

    val server = LogoLanguageServer()
    val launcher = LSPLauncher.createServerLauncher(server, System.`in`, stdout)
    server.connect(launcher.remoteProxy)
    launcher.startListening()
}
