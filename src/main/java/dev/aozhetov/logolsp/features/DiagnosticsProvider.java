package dev.aozhetov.logolsp.features;

import dev.aozhetov.logolsp.analysis.Document;
import dev.aozhetov.logolsp.analysis.SymbolTable;
import dev.aozhetov.logolsp.parser.ParseError;
import dev.aozhetov.logolsp.parser.ast.*;
import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.DiagnosticSeverity;

import java.util.ArrayList;
import java.util.List;

public final class DiagnosticsProvider {

    public static List<Diagnostic> compute(Document doc) {
        List<Diagnostic> out = new ArrayList<>();

        for (ParseError e : doc.parseResult().errors()) {
            Diagnostic d = new Diagnostic(
                    doc.positions().toRange(e.range()), e.message(),
                    DiagnosticSeverity.Error, "logo-lsp");
            d.setCode("LOGO001");
            out.add(d);
        }

        walk(doc.parseResult().program(), null, doc, out);
        return out;
    }

    private static void walk(Node n, String enclosing, Document doc, List<Diagnostic> out) {
        switch (n) {
            case Program p -> { for (var i : p.items()) walk((Node) i, enclosing, doc, out); }
            case ProcedureDef d -> {
                for (var s : d.body()) walk(s, d.name(), doc, out);
            }
            case Statement.Call c -> {
                checkCall(c.target(), c.targetRange(), c.args().size(), doc, out);
                for (var a : c.args()) walk(a, enclosing, doc, out);
            }
            case Statement.Repeat r -> {
                walk(r.count(), enclosing, doc, out);
                for (var s : r.body()) walk(s, enclosing, doc, out);
            }
            case Statement.If i -> {
                walk(i.cond(), enclosing, doc, out);
                for (var s : i.body()) walk(s, enclosing, doc, out);
            }
            case Statement.IfElse ie -> {
                walk(ie.cond(), enclosing, doc, out);
                for (var s : ie.thenBody()) walk(s, enclosing, doc, out);
                for (var s : ie.elseBody()) walk(s, enclosing, doc, out);
            }
            case Statement.Make m -> walk(m.value(), enclosing, doc, out);
            case Statement.Output o -> walk(o.value(), enclosing, doc, out);
            case Expression.VarRef v -> {
                if (doc.symbols().lookupVar(v.name(), enclosing).isEmpty()) {
                    Diagnostic d = new Diagnostic(
                            doc.positions().toRange(v.range()),
                            "unknown variable :" + v.name(),
                            DiagnosticSeverity.Error, "logo-lsp");
                    d.setCode("LOGO003");
                    out.add(d);
                }
            }
            case Expression.BinaryOp b -> { walk(b.left(), enclosing, doc, out); walk(b.right(), enclosing, doc, out); }
            case Expression.ListLit ll -> { for (var i : ll.items()) walk(i, enclosing, doc, out); }
            case Expression.CallExpr ce -> {
                checkCall(ce.target(), ce.targetRange(), ce.args().size(), doc, out);
                for (var a : ce.args()) walk(a, enclosing, doc, out);
            }
            default -> {}
        }
    }

    private static void checkCall(String name, Range nameRange, int actual, Document doc, List<Diagnostic> out) {
        var procOpt = doc.symbols().lookupProc(name);
        if (procOpt.isEmpty()) {
            Diagnostic d = new Diagnostic(
                    doc.positions().toRange(nameRange),
                    "unknown procedure '" + name + "'",
                    DiagnosticSeverity.Error, "logo-lsp");
            d.setCode("LOGO002");
            out.add(d);
            return;
        }
        SymbolTable.Procedure proc = procOpt.get();
        if (proc.arity() != actual) {
            Diagnostic d = new Diagnostic(
                    doc.positions().toRange(nameRange),
                    "'" + name + "' expects " + proc.arity() + " arg(s), got " + actual,
                    DiagnosticSeverity.Warning, "logo-lsp");
            d.setCode("LOGO004");
            out.add(d);
        }
    }
}
