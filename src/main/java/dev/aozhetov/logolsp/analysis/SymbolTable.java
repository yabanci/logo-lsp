package dev.aozhetov.logolsp.analysis;

import dev.aozhetov.logolsp.parser.ast.*;

import java.util.*;

public final class SymbolTable {

    public enum ProcKind { USER, BUILTIN }

    public record Procedure(String name, ProcKind kind, int arity, Range definitionRange) {}

    public record VarDef(String name, Range range, boolean isParameter, String enclosingProc) {}

    private final Map<String, Procedure> procedures = new HashMap<>();
    private final Map<String, VarDef> globals = new LinkedHashMap<>();
    private final Map<String, Map<String, VarDef>> parameters = new HashMap<>();

    private SymbolTable() {}

    public static SymbolTable build(Program program) {
        SymbolTable st = new SymbolTable();
        st.seedBuiltins();
        for (Program.TopLevel item : program.items()) {
            if (item instanceof ProcedureDef def) st.indexProcedure(def);
        }
        for (Program.TopLevel item : program.items()) {
            if (item instanceof Statement s) st.collectGlobals(s, null);
            if (item instanceof ProcedureDef def) {
                for (Statement s : def.body()) st.collectGlobals(s, def.name().toLowerCase(Locale.ROOT));
            }
        }
        return st;
    }

    private void seedBuiltins() {
        for (var e : Builtins.ARITY.entrySet()) {
            procedures.putIfAbsent(e.getKey(),
                    new Procedure(e.getKey(), ProcKind.BUILTIN, e.getValue(), Range.of(0, 0)));
        }
    }

    private void indexProcedure(ProcedureDef def) {
        String key = def.name().toLowerCase(Locale.ROOT);
        procedures.put(key, new Procedure(def.name(), ProcKind.USER, def.params().size(), def.nameRange()));
        Map<String, VarDef> ps = new HashMap<>();
        for (ProcedureDef.Parameter p : def.params()) {
            ps.put(p.name().toLowerCase(Locale.ROOT),
                    new VarDef(p.name(), p.range(), true, key));
        }
        parameters.put(key, ps);
    }

    private void collectGlobals(Statement s, String scope) {
        switch (s) {
            case Statement.Make m -> {
                String k = m.varName().toLowerCase(Locale.ROOT);
                globals.putIfAbsent(k, new VarDef(m.varName(), m.varNameRange(), false, null));
            }
            case Statement.Repeat r -> r.body().forEach(b -> collectGlobals(b, scope));
            case Statement.If i -> i.body().forEach(b -> collectGlobals(b, scope));
            case Statement.IfElse ie -> {
                ie.thenBody().forEach(b -> collectGlobals(b, scope));
                ie.elseBody().forEach(b -> collectGlobals(b, scope));
            }
            default -> {}
        }
    }

    public Optional<Procedure> lookupProc(String name) {
        return Optional.ofNullable(procedures.get(name.toLowerCase(Locale.ROOT)));
    }

    public Optional<VarDef> lookupVar(String name, String enclosingProc) {
        String k = name.toLowerCase(Locale.ROOT);
        if (enclosingProc != null) {
            Map<String, VarDef> ps = parameters.get(enclosingProc.toLowerCase(Locale.ROOT));
            if (ps != null && ps.containsKey(k)) return Optional.of(ps.get(k));
        }
        return Optional.ofNullable(globals.get(k));
    }

    public Collection<Procedure> allProcedures() { return procedures.values(); }
    public Collection<VarDef> allGlobals() { return globals.values(); }
}
