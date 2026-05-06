package dev.aozhetov.logolsp.features;

import dev.aozhetov.logolsp.analysis.Document;
import dev.aozhetov.logolsp.analysis.SymbolTable;
import dev.aozhetov.logolsp.parser.ast.*;
import org.eclipse.lsp4j.Location;

import java.util.List;
import java.util.Optional;

public final class DefinitionProvider {

    public static List<Location> resolve(Document doc, int offset) {
        Expression.VarRef varHit = findVarRef(doc.parseResult().program(), offset, null);
        if (varHit != null) {
            String enclosing = enclosingProcName(doc, offset);
            Optional<SymbolTable.VarDef> v = doc.symbols().lookupVar(varHit.name(), enclosing);
            return v.map(def -> List.of(new Location(doc.uri(), doc.positions().toRange(def.range()))))
                    .orElse(List.of());
        }
        String callTarget = findCallAt(doc.parseResult().program(), offset);
        if (callTarget != null) {
            return doc.symbols().lookupProc(callTarget)
                    .filter(p -> p.kind() == SymbolTable.ProcKind.USER)
                    .map(p -> List.of(new Location(doc.uri(), doc.positions().toRange(p.definitionRange()))))
                    .orElse(List.of());
        }
        return List.of();
    }

    private static Expression.VarRef findVarRef(Node node, int offset, Expression.VarRef best) {
        switch (node) {
            case Expression.VarRef v -> {
                if (v.range().contains(offset)) return v;
            }
            case Program p -> {
                for (var i : p.items()) best = findVarRef((Node) i, offset, best);
            }
            case ProcedureDef d -> {
                for (var s : d.body()) best = findVarRef(s, offset, best);
            }
            case Statement.Call c -> {
                for (var a : c.args()) best = findVarRef(a, offset, best);
            }
            case Statement.Repeat r -> {
                best = findVarRef(r.count(), offset, best);
                for (var s : r.body()) best = findVarRef(s, offset, best);
            }
            case Statement.If i -> {
                best = findVarRef(i.cond(), offset, best);
                for (var s : i.body()) best = findVarRef(s, offset, best);
            }
            case Statement.IfElse ie -> {
                best = findVarRef(ie.cond(), offset, best);
                for (var s : ie.thenBody()) best = findVarRef(s, offset, best);
                for (var s : ie.elseBody()) best = findVarRef(s, offset, best);
            }
            case Statement.Make m -> best = findVarRef(m.value(), offset, best);
            case Statement.Output o -> best = findVarRef(o.value(), offset, best);
            case Expression.BinaryOp b -> {
                best = findVarRef(b.left(), offset, best);
                best = findVarRef(b.right(), offset, best);
            }
            case Expression.ListLit ll -> {
                for (var i : ll.items()) best = findVarRef(i, offset, best);
            }
            case Expression.CallExpr ce -> {
                for (var a : ce.args()) best = findVarRef(a, offset, best);
            }
            default -> {}
        }
        return best;
    }

    static String findCallAt(Node node, int offset) {
        switch (node) {
            case Statement.Call c -> {
                if (c.targetRange().contains(offset)) return c.target();
                for (var a : c.args()) { String hit = findCallAt(a, offset); if (hit != null) return hit; }
            }
            case Expression.CallExpr ce -> {
                if (ce.targetRange().contains(offset)) return ce.target();
                for (var a : ce.args()) { String hit = findCallAt(a, offset); if (hit != null) return hit; }
            }
            case Program p -> {
                for (var i : p.items()) { String hit = findCallAt((Node) i, offset); if (hit != null) return hit; }
            }
            case ProcedureDef d -> {
                for (var s : d.body()) { String hit = findCallAt(s, offset); if (hit != null) return hit; }
            }
            case Statement.Repeat r -> {
                String hit = findCallAt(r.count(), offset);
                if (hit != null) return hit;
                for (var s : r.body()) { hit = findCallAt(s, offset); if (hit != null) return hit; }
            }
            case Statement.If i -> {
                String hit = findCallAt(i.cond(), offset);
                if (hit != null) return hit;
                for (var s : i.body()) { hit = findCallAt(s, offset); if (hit != null) return hit; }
            }
            case Statement.IfElse ie -> {
                String hit = findCallAt(ie.cond(), offset);
                if (hit != null) return hit;
                for (var s : ie.thenBody()) { hit = findCallAt(s, offset); if (hit != null) return hit; }
                for (var s : ie.elseBody()) { hit = findCallAt(s, offset); if (hit != null) return hit; }
            }
            case Statement.Make m -> { return findCallAt(m.value(), offset); }
            case Statement.Output o -> { return findCallAt(o.value(), offset); }
            case Expression.BinaryOp b -> {
                String hit = findCallAt(b.left(), offset);
                return hit != null ? hit : findCallAt(b.right(), offset);
            }
            case Expression.ListLit ll -> {
                for (var i : ll.items()) { String hit = findCallAt(i, offset); if (hit != null) return hit; }
            }
            default -> {}
        }
        return null;
    }

    private static String enclosingProcName(Document doc, int offset) {
        for (var item : doc.parseResult().program().items()) {
            if (item instanceof ProcedureDef def && def.range().contains(offset)) return def.name();
        }
        return null;
    }
}
