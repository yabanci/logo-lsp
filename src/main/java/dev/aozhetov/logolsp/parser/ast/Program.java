package dev.aozhetov.logolsp.parser.ast;

import java.util.List;

public record Program(List<TopLevel> items, Range range) implements Node {
    public sealed interface TopLevel permits ProcedureDef, Statement {}
}
