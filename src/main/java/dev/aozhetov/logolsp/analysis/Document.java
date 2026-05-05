package dev.aozhetov.logolsp.analysis;

import dev.aozhetov.logolsp.parser.ParseResult;
import dev.aozhetov.logolsp.parser.Parser;

public record Document(String uri, String source, ParseResult parseResult, SymbolTable symbols, Positions positions) {

    public static Document analyze(String uri, String source) {
        ParseResult r = Parser.parse(source);
        SymbolTable st = SymbolTable.build(r.program());
        return new Document(uri, source, r, st, new Positions(source));
    }
}
