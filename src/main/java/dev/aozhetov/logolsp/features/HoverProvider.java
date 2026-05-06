package dev.aozhetov.logolsp.features;

import dev.aozhetov.logolsp.analysis.Builtins;
import dev.aozhetov.logolsp.analysis.Document;
import dev.aozhetov.logolsp.analysis.SymbolTable;
import org.eclipse.lsp4j.Hover;
import org.eclipse.lsp4j.MarkupContent;
import org.eclipse.lsp4j.MarkupKind;

public final class HoverProvider {

    public static Hover hover(Document doc, int offset) {
        String call = DefinitionProvider.findCallAt(doc.parseResult().program(), offset);
        if (call != null) {
            String builtin = Builtins.docFor(call);
            if (builtin != null) return md("**" + call + "** (built-in)\n\n" + builtin);
            return doc.symbols().lookupProc(call)
                    .filter(p -> p.kind() == SymbolTable.ProcKind.USER)
                    .map(p -> md("**" + p.name() + "** — user procedure, arity " + p.arity()))
                    .orElse(null);
        }
        return null;
    }

    private static Hover md(String s) {
        return new Hover(new MarkupContent(MarkupKind.MARKDOWN, s));
    }
}
