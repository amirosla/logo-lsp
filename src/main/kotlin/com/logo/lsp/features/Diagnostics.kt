package com.logo.lsp.features

import com.logo.lsp.analysis.DocumentAnalysis
import com.logo.lsp.analysis.RefKind
import org.eclipse.lsp4j.Diagnostic
import org.eclipse.lsp4j.DiagnosticSeverity
import org.eclipse.lsp4j.Position
import org.eclipse.lsp4j.Range

object DiagnosticsProvider {
    fun provide(analysis: DocumentAnalysis): List<Diagnostic> {
        val result = mutableListOf<Diagnostic>()

        // Syntax errors from parser
        for (err in analysis.parseErrors) {
            result.add(Diagnostic(
                Range(Position(err.range.startLine, err.range.startCol),
                      Position(err.range.endLine, err.range.endCol)),
                err.message,
                DiagnosticSeverity.Error,
                "logo-lsp"
            ))
        }

        // Undefined procedure calls
        for (ref in analysis.procedureRefs) {
            if (ref.kind != RefKind.PROCEDURE) continue
            val name = ref.name
            if (!Builtins.isBuiltin(name) && !Builtins.isKeyword(name) &&
                !analysis.procedures.containsKey(name) &&
                name != "TRUE" && name != "FALSE") {
                result.add(Diagnostic(
                    ref.range.toLsp4jDiag(),
                    "Undefined procedure: $name",
                    DiagnosticSeverity.Error,
                    "logo-lsp"
                ))
            }
        }

        // Undefined variable references (warning, not error — LOGO is dynamic)
        for (ref in analysis.variableRefs) {
            if (ref.kind != RefKind.VARIABLE) continue
            val name = ref.name.lowercase()
            if (!analysis.variables.containsKey(name)) {
                result.add(Diagnostic(
                    ref.range.toLsp4jDiag(),
                    "Variable ':${ref.name}' may not be defined",
                    DiagnosticSeverity.Warning,
                    "logo-lsp"
                ))
            }
        }

        return result
    }

    private fun com.logo.lsp.parser.Range.toLsp4jDiag() =
        Range(Position(startLine, startCol), Position(endLine, endCol))
}
