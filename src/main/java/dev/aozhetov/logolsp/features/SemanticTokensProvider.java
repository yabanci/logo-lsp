package dev.aozhetov.logolsp.features;

import dev.aozhetov.logolsp.analysis.Document;
import dev.aozhetov.logolsp.parser.Lexer;
import dev.aozhetov.logolsp.parser.Token;
import org.eclipse.lsp4j.Position;
import org.eclipse.lsp4j.SemanticTokens;
import org.eclipse.lsp4j.SemanticTokensLegend;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SemanticTokensProvider {

    public static final List<String> TYPES = List.of(
            "keyword", "function", "parameter", "variable",
            "number", "string", "comment", "operator");
    public static final List<String> MODIFIERS = List.of("declaration");

    public static SemanticTokensLegend legend() {
        return new SemanticTokensLegend(TYPES, MODIFIERS);
    }

    public static SemanticTokens compute(Document doc) {
        List<Token> tokens = new Lexer(doc.source()).lex();
        List<int[]> emit = new ArrayList<>();
        boolean expectProcName = false;
        boolean inParamList = false;
        for (Token t : tokens) {
            int typeIdx = -1;
            int modBits = 0;
            switch (t.type()) {
                case NUMBER -> typeIdx = TYPES.indexOf("number");
                case STRING_LITERAL -> typeIdx = TYPES.indexOf("string");
                case PLUS, MINUS, STAR, SLASH, EQ, LT, GT, LE, GE -> typeIdx = TYPES.indexOf("operator");
                case TO -> { typeIdx = TYPES.indexOf("keyword"); expectProcName = true; inParamList = false; }
                case END -> { typeIdx = TYPES.indexOf("keyword"); inParamList = false; }
                case NEWLINE -> { expectProcName = false; inParamList = false; }
                case VARIABLE -> {
                    String n = t.text().substring(1);
                    String enclosing = enclosingProcAt(doc, t.offset());
                    var v = doc.symbols().lookupVar(n, enclosing);
                    typeIdx = v.isPresent() && v.get().isParameter()
                            ? TYPES.indexOf("parameter")
                            : TYPES.indexOf("variable");
                    if (inParamList) modBits = 1;
                }
                case WORD -> {
                    if (expectProcName) {
                        typeIdx = TYPES.indexOf("function");
                        modBits = 1;
                        expectProcName = false;
                        inParamList = true;
                    } else {
                        inParamList = false;
                        if (isKeywordWord(t.text())) {
                            typeIdx = TYPES.indexOf("keyword");
                        } else if (doc.symbols().lookupProc(t.text()).isPresent()) {
                            typeIdx = TYPES.indexOf("function");
                        }
                    }
                }
                default -> { inParamList = false; }
            }
            if (typeIdx >= 0) {
                Position p = doc.positions().toPosition(t.offset());
                emit.add(new int[]{p.getLine(), p.getCharacter(), t.length(), typeIdx, modBits});
            }
        }
        emit.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));
        List<Integer> data = new ArrayList<>(emit.size() * 5);
        int prevLine = 0, prevChar = 0;
        for (int[] e : emit) {
            int dLine = e[0] - prevLine;
            int dChar = dLine == 0 ? e[1] - prevChar : e[1];
            data.add(dLine);
            data.add(dChar);
            data.add(e[2]);
            data.add(e[3]);
            data.add(e[4]);
            prevLine = e[0];
            prevChar = e[1];
        }
        return new SemanticTokens(data);
    }

    private static boolean isKeywordWord(String text) {
        return switch (text.toLowerCase(Locale.ROOT)) {
            case "repeat", "if", "ifelse", "make", "output", "stop", "and", "or", "not" -> true;
            default -> false;
        };
    }

    private static String enclosingProcAt(Document doc, int offset) {
        for (var item : doc.parseResult().program().items()) {
            if (item instanceof dev.aozhetov.logolsp.parser.ast.ProcedureDef def
                    && def.range().contains(offset)) {
                return def.name();
            }
        }
        return null;
    }
}
