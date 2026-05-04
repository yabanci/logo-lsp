package dev.aozhetov.logolsp.parser.ast;

import java.util.List;

public record ProcedureDef(
        String name,
        Range nameRange,
        List<Parameter> params,
        List<Statement> body,
        Range range)
        implements Node, Program.TopLevel {

    public record Parameter(String name, Range range) {}
}
