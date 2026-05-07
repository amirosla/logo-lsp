package com.logo.lsp.features

import com.logo.lsp.analysis.DocumentAnalysis
import com.logo.lsp.analysis.RefKind
import com.logo.lsp.parser.Range
import org.eclipse.lsp4j.Location
import org.eclipse.lsp4j.Position

object DefinitionProvider {
    fun provide(analysis: DocumentAnalysis, uri: String, line: Int, col: Int): Location? {
        val ref = findRefAt(analysis, line, col) ?: return null
        return when (ref.kind) {
            RefKind.PROCEDURE -> {
                val sym = analysis.procedures[ref.name] ?: return null
                Location(uri, sym.nameRange.toLsp4j())
            }
            RefKind.VARIABLE -> {
                val sym = analysis.variables[ref.name.lowercase()] ?: return null
                Location(uri, sym.nameRange.toLsp4j())
            }
        }
    }

    private fun findRefAt(analysis: DocumentAnalysis, line: Int, col: Int): com.logo.lsp.analysis.Reference? {
        val allRefs = analysis.procedureRefs + analysis.variableRefs
        return allRefs.firstOrNull { ref ->
            val r = ref.range
            r.startLine == line && col >= r.startCol && col <= r.endCol
        }
    }
}

fun Range.toLsp4j(): org.eclipse.lsp4j.Range =
    org.eclipse.lsp4j.Range(
        Position(startLine, startCol),
        Position(endLine, endCol)
    )
